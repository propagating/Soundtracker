/*
 * Copyright (c) 2026, propagating <propagating@protonmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.soundtracker.route;

import net.runelite.api.coords.WorldPoint;

/** Plain geometry for route advice: tile distance and an eight-point compass heading. */
public final class Heading
{
	/** Closer than this and we say "here" rather than quote a direction. */
	static final int HERE_TILES = 10;

	private static final String[] NAMES = {
		"east", "north-east", "north", "north-west", "west", "south-west", "south", "south-east"
	};

	private Heading()
	{
	}

	/** Chebyshev distance in tiles on the x/y plane; floors are ignored. */
	public static int distance(WorldPoint a, WorldPoint b)
	{
		return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
	}

	/** Compass name of the way from {@code from} to {@code to}; "here" when they coincide. */
	public static String compass(WorldPoint from, WorldPoint to)
	{
		int dx = to.getX() - from.getX();
		int dy = to.getY() - from.getY();
		if (dx == 0 && dy == 0)
		{
			return "here";
		}
		// OSRS y grows northward, so atan2(dy, dx) puts north at 90 degrees
		double degrees = Math.toDegrees(Math.atan2(dy, dx));
		if (degrees < 0)
		{
			degrees += 360;
		}
		int index = (int) Math.round(degrees / 45.0) % 8;
		return NAMES[index];
	}

	/** "here" within {@link #HERE_TILES}, otherwise "about N tiles <heading>". */
	public static String describe(WorldPoint from, WorldPoint to)
	{
		int d = distance(from, to);
		if (d < HERE_TILES)
		{
			return "here";
		}
		return "about " + d + " tiles " + compass(from, to);
	}
}
