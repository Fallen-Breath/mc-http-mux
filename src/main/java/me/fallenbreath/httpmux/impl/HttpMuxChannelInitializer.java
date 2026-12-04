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

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import me.fallenbreath.httpmux.mixins.ServerConnectionListenerChannelInitializerAccessor;

public class HttpMuxChannelInitializer extends ChannelInitializer<Channel>
{
	public static final String SNIFFER_TIMEOUT = "httpmux_sniffer_timeout";
	public static final String SNIFFER = "httpmux_sniffer";
	private final ServerConnectionListenerChannelInitializerAccessor vanillaInitializer;

	public HttpMuxChannelInitializer(ChannelHandler vanillaInitializer)
	{
		this.vanillaInitializer = (ServerConnectionListenerChannelInitializerAccessor)vanillaInitializer;
	}

	public static ChannelHandler wrap(ChannelHandler original)
	{
		return HandlerRegistry.isEmpty() ? original : new HttpMuxChannelInitializer(original);
	}

	@Override
	protected void initChannel(Channel channel)
	{
		VanillaHandlerRestorer restorer = VanillaHandlerRestorer.once(ctx -> {
			ctx.pipeline().remove(SNIFFER_TIMEOUT);
			this.vanillaInitializer.invokeInitChannel(channel);
			// vanilla handlers need this to init something
			ctx.pipeline().fireChannelActive();
			// Removing the decoder forwards its unread bytes to the vanilla handlers.
			ctx.pipeline().remove(SNIFFER);
		});

		channel.pipeline().addLast(SNIFFER_TIMEOUT, new IdleStateHandler(10, 0, 0)
		{
			@Override
			protected void channelIdle(ChannelHandlerContext ctx, IdleStateEvent event)
			{
				restorer.restore(ctx);
			}
		});
		channel.pipeline().addLast(SNIFFER, new HttpRequestSniffer(restorer));
	}
}
