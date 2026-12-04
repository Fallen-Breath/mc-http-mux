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

package me.fallenbreath.httpmux;

//#if MC >= 1.18
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//#else
//$$ import org.apache.logging.log4j.LogManager;
//$$ import org.apache.logging.log4j.Logger;
//#endif

@net.minecraftforge.fml.common.Mod(HttpMuxMod.MOD_ID)
@net.neoforged.fml.common.Mod(HttpMuxMod.MOD_ID)
public class HttpMuxMod
{
	public static final Logger LOGGER =
			//#if MC >= 1.18
			LoggerFactory.getLogger(HttpMuxMod.class);
			//#else
			//$$ LogManager.getLogger();
			//#endif

	public static final String MOD_ID = "httpmux";
}
