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
import java.util.Objects;

public class HttpConnectionHandler extends SimpleChannelInboundHandler<FullHttpRequest>
{
	private final Registration selected;
	private boolean responded;

	public HttpConnectionHandler(Registration selected)
	{
		this.selected = selected;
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
			try
			{
				response = Objects.requireNonNull(this.selected.handler.handle(ctx.channel().remoteAddress(), request), "Missing HTTP response");
			}
			catch (Exception e)
			{
				HttpMuxMod.LOGGER.error("HTTP handler failed for " + this.selected.modId, e);
				response = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.INTERNAL_SERVER_ERROR);
			}
		}

		response.headers().set(HttpHeaderNames.DATE, new Date());
		response.headers().remove(HttpHeaderNames.TRANSFER_ENCODING);
		response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
		response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);
		ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause)
	{
		HttpMuxMod.LOGGER.error("HTTP connection failed for " + this.selected.modId, cause);
		ctx.close();
	}
}
