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

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import me.fallenbreath.httpmux.HttpMuxMod;
import me.fallenbreath.httpmux.impl.HandlerRegistry.Registration;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class HttpConnectionHandler extends SimpleChannelInboundHandler<FullHttpRequest>
{
	private final List<Registration> candidates;
	private boolean responded;

	public HttpConnectionHandler(List<Registration> candidates)
	{
		this.candidates = candidates;
	}

	@Override
	protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request)
	{
		if (this.responded)
		{
			return;
		}
		this.responded = true;
		FullHttpResponse response;
		if (request.decoderResult().isFailure())
		{
			response = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.BAD_REQUEST);
		}
		else
		{
			response = this.handleRequest(ctx, request);
		}

		response.headers().set(HttpHeaderNames.DATE, new Date());
		response.headers().remove(HttpHeaderNames.TRANSFER_ENCODING);
		int status = response.status().code();
		boolean forbidsContentLength = (status >= 100 && status < 200)
				|| status == 204
				|| (HttpMethod.CONNECT.equals(request.method()) && status >= 200 && status < 300);
		if (forbidsContentLength)
		{
			response.headers().remove(HttpHeaderNames.CONTENT_LENGTH);
		}
		else if (!HttpMethod.HEAD.equals(request.method()) && status != 304)
		{
			response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
		}
		response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);
		ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
	}

	private FullHttpResponse handleRequest(ChannelHandlerContext ctx, FullHttpRequest request)
	{
		for (Registration candidate : this.candidates)
		{
			try
			{
				FullHttpRequest candidateRequest = request.replace(request.content().duplicate().asReadOnly());
				Optional<FullHttpResponse> response = Objects.requireNonNull(
						candidate.handler.handle(ctx.channel().remoteAddress(), candidateRequest),
						"Missing HTTP handler result"
				);
				if (response.isPresent())
				{
					return response.get();
				}
			}
			catch (Exception e)
			{
				HttpMuxMod.LOGGER.error("HTTP handler failed for " + candidate.modId, e);
				return new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.INTERNAL_SERVER_ERROR);
			}
		}
		return new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.NOT_FOUND);
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause)
	{
		HttpMuxMod.LOGGER.error("HTTP connection failed", cause);
		ctx.close();
	}
}
