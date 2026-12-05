/*
 * This file is part of the HTTP Mux project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Fallen_Breath and contributors
 *
 * HTTP Mux is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * HTTP Mux is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with HTTP Mux.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.httpmux.impl;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.http.HttpContentCompressor;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.timeout.ReadTimeoutHandler;
import me.fallenbreath.httpmux.HttpMuxMod;
import me.fallenbreath.httpmux.impl.HandlerRegistry.Registration;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//#if MC >= 1.18
import io.netty.handler.codec.compression.CompressionOptions;
//#endif

public class HttpRequestSniffer extends ByteToMessageDecoder
{
	private static final String[] METHODS = {"GET", "HEAD", "POST", "PUT", "DELETE", "CONNECT", "OPTIONS", "TRACE", "PATCH"};
	private static final String[] REQUEST_PREFIXES = Arrays.stream(METHODS).map(method -> method + " ").toArray(String[]::new);
	private static final int MAX_PREFIX_BYTES = 4;
	private static final int MAX_LINE_BYTES = 4096;
	private static final Pattern REQUEST_FIRST_LINE = Pattern.compile("(" + String.join("|", METHODS) + ") ([!-~]+) HTTP/1\\.[01]\r");

	private final VanillaHandlerRestorer restorer;
	private int scannedBytes;

	public HttpRequestSniffer(VanillaHandlerRestorer restorer)
	{
		this.restorer = restorer;
	}

	private static boolean matchesPrefix(ByteBuf input)
	{
		int length = Math.min(MAX_PREFIX_BYTES, input.readableBytes());
		int start = input.readerIndex();
		for (String prefix : REQUEST_PREFIXES)
		{
			int end = Math.min(length, prefix.length());
			int i = 0;
			while (i < end && input.getByte(start + i) == prefix.charAt(i))
			{
				i++;
			}
			if (i == end)
			{
				return true;
			}
		}
		return false;
	}

	@Override
	protected void decode(ChannelHandlerContext ctx, ByteBuf input, List<Object> out)
	{
		if (this.scannedBytes < MAX_PREFIX_BYTES && !matchesPrefix(input))
		{
			// Case 1: Not the HTTP request
			this.restorer.restore(ctx);
			return;
		}

		int start = input.readerIndex();
		int end = Math.min(input.readableBytes(), MAX_LINE_BYTES);
		int lf = input.indexOf(start + this.scannedBytes, start + end, (byte)'\n');
		if (lf < 0)
		{
			if (end == MAX_LINE_BYTES)
			{
				this.restorer.restore(ctx);
				return;
			}
			// Case 2: Not enough data
			this.scannedBytes = end;
			return;
		}

		Matcher line = REQUEST_FIRST_LINE.matcher(input.toString(start, lf - start, StandardCharsets.US_ASCII));
		List<Registration> candidates = line.matches() ? HandlerRegistry.findCandidates(line.group(1), line.group(2)) : Collections.emptyList();
		if (candidates.isEmpty())
		{
			this.restorer.restore(ctx);
			return;
		}

		// Case 3: It's what we what
		this.setupForHttp(ctx, candidates);
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause)
	{
		HttpMuxMod.LOGGER.error("HTTP protocol detection failed", cause);
		ctx.close();
	}

	private void setupForHttp(ChannelHandlerContext ctx, List<Registration> candidates)
	{
		ctx.pipeline().remove(HttpMuxChannelInitializer.SNIFFER_TIMEOUT);
		ctx.pipeline().addLast(new ReadTimeoutHandler(10));
		ctx.pipeline().addLast(new HttpServerCodec());
		ctx.pipeline().addLast(new HttpObjectAggregator(64 * 1024));
		//#if MC >= 1.18
		ctx.pipeline().addLast(new HttpContentCompressor(256, new CompressionOptions[]{}));
		//#else
		//$$ // Netty 4.1.25 requires the zlib defaults when setting a size threshold.
		//$$ ctx.pipeline().addLast(new HttpContentCompressor(6, 15, 8, 256));
		//#endif
		ctx.pipeline().addLast(new HttpConnectionHandler(candidates));
		ctx.pipeline().remove(HttpMuxChannelInitializer.SNIFFER);
	}
}
