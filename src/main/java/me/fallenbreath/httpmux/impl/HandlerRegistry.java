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

import me.fallenbreath.httpmux.HttpMuxMod;
import me.fallenbreath.httpmux.api.HttpHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HandlerRegistry
{
	private static final List<Registration> HANDLERS = new ArrayList<>();

	public static void register(String modId, HttpHandler handler)
	{
		HANDLERS.add(new Registration(Objects.requireNonNull(modId), Objects.requireNonNull(handler)));
	}

	public static boolean isEmpty()
	{
		return HANDLERS.isEmpty();
	}

	public static List<Registration> findCandidates(String method, String requestTarget)
	{
		List<Registration> candidates = new ArrayList<>();
		for (Registration entry : HANDLERS)
		{
			try
			{
				if (entry.handler.mayHandle(method, requestTarget))
				{
					candidates.add(entry);
				}
			}
			catch (RuntimeException e)
			{
				HttpMuxMod.LOGGER.error("HTTP route matcher failed for " + entry.modId, e);
			}
		}
		return candidates;
	}

	public static class Registration
	{
		public final String modId;
		public final HttpHandler handler;

		public Registration(String modId, HttpHandler handler)
		{
			this.modId = modId;
			this.handler = handler;
		}
	}
}
