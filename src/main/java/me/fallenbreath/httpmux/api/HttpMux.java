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

import me.fallenbreath.httpmux.impl.HandlerRegistry;

public class HttpMux
{
	/**
	 * Register an {@link HttpHandler} for incoming HTTP requests.
	 * <p>
	 * Call this during mod initialization. Handlers are tried in registration order,
	 * and the first one to return a response handles the request.
	 *
	 * @param modId   The mod ID of the caller
	 * @param handler The HTTP handler to register
	 */
	public static void register(String modId, HttpHandler handler)
	{
		HandlerRegistry.register(modId, handler);
	}
}
