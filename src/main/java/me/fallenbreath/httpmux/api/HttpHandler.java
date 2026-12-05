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
import java.util.Optional;

/**
 * Handler for HTTP requests multiplexed on the Minecraft server port.
 * Register implementations via {@link HttpMux#register}.
 * <p>
 * Callbacks are invoked on Netty event loop threads and may run concurrently
 * across different connections. Implementations should not block.
 */
public interface HttpHandler
{
	/**
	 * Test whether this handler may handle an incoming HTTP request based on its request line.
	 * <p>
	 * Implementations should be fast and free of side effects. Returning {@code true}
	 * only marks this handler as a candidate, which may still decline the request in {@link #handle}.
	 *
	 * @param method        The case-sensitive HTTP method, e.g. {@code "GET"}
	 * @param requestTarget The raw request-target from the request line, including any query string
	 * @return {@code true} to become a candidate, or {@code false} to skip the request
	 */
	boolean mayHandle(String method, String requestTarget);

	/**
	 * Handle a candidate HTTP request, or return {@link Optional#empty()} to pass it to the next candidate.
	 * <p>
	 * Treat {@code request} as read-only and do not release it.
	 * HTTP Mux takes over the lifecycle of any returned response.
	 * If all candidates decline, a {@code 404} response is sent.
	 *
	 * @param remoteAddress The remote client address
	 * @param request       The HTTP request, valid only for the duration of this call
	 * @return A non-null {@link Optional} containing the response to send, or {@link Optional#empty()} to decline
	 * @throws Exception If request handling fails, aborting dispatch to remaining candidates with a {@code 500} response
	 */
	Optional<FullHttpResponse> handle(SocketAddress remoteAddress, FullHttpRequest request) throws Exception;
}
