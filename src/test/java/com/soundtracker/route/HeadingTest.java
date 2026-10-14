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
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class HeadingTest
{
	private static final WorldPoint O = new WorldPoint(3000, 3000, 0);

	@Test
	public void distanceIsChebyshevIgnoringPlane()
	{
		assertEquals(40, Heading.distance(O, new WorldPoint(3040, 3010, 1)));
		assertEquals(25, Heading.distance(O, new WorldPoint(2990, 2975, 0)));
	}

	@Test
	public void eightCompassPoints()
	{
		assertEquals("north", Heading.compass(O, new WorldPoint(3000, 3050, 0)));
		assertEquals("south", Heading.compass(O, new WorldPoint(3000, 2950, 0)));
		assertEquals("east", Heading.compass(O, new WorldPoint(3050, 3000, 0)));
		assertEquals("west", Heading.compass(O, new WorldPoint(2950, 3000, 0)));
		assertEquals("north-east", Heading.compass(O, new WorldPoint(3050, 3050, 0)));
		assertEquals("north-west", Heading.compass(O, new WorldPoint(2950, 3050, 0)));
		assertEquals("south-east", Heading.compass(O, new WorldPoint(3050, 2950, 0)));
		assertEquals("south-west", Heading.compass(O, new WorldPoint(2950, 2950, 0)));
		assertEquals("here", Heading.compass(O, O));
	}

	@Test
	public void nearlyNorthIsNorth()
	{
		assertEquals("north", Heading.compass(O, new WorldPoint(3005, 3100, 0)));
	}

	@Test
	public void describeRoundsSmallDistancesToHere()
	{
		assertEquals("here", Heading.describe(O, new WorldPoint(3004, 3009, 0)));
		assertEquals("about 100 tiles north", Heading.describe(O, new WorldPoint(3005, 3100, 0)));
	}
}
