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

package me.fallenbreath.httpmux.api;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

import java.net.SocketAddress;

/**
 * Handler for HTTP requests multiplexed on the Minecraft server port.
 * Register implementations via {@link HttpMux#register}.
 * <p>
 * Callbacks are invoked on Netty event loop threads and may run concurrently
 * across different connections.
 */
public interface HttpHandler
{
	/**
	 * Test whether this handler should handle an incoming HTTP request.
	 * <p>
	 * Implementations should be fast and free of side effects.
	 *
	 * @param method        The case-sensitive HTTP method, e.g. {@code "GET"}
	 * @param requestTarget The raw request-target from the request line, including any query string
	 * @return {@code true} to take over the request, or {@code false} to skip it
	 */
	boolean matches(String method, String requestTarget);

	/**
	 * Handle a matched HTTP request and return the response.
	 *
	 * @param remoteAddress The remote client address
	 * @param request       The HTTP request, valid only for the duration of this call
	 * @return A non-null HTTP response, whose lifecycle is then managed by HTTP Mux
	 * @throws Exception If request handling fails
	 */
	FullHttpResponse handle(SocketAddress remoteAddress, FullHttpRequest request) throws Exception;
}
