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

import com.google.gson.Gson;
import java.io.StringReader;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RouteAdvisorTest
{
	private static RouteAdvisor advisor(String json)
	{
		TeleportStore store = new TeleportStore(new Gson(), "/unused.json");
		store.load(new StringReader(json));
		return new RouteAdvisor(store);
	}

	private static final String THREE = "["
		+ "{\"name\":\"Far\",\"how\":\"h\",\"kind\":\"spell\",\"x\":3500,\"y\":3500,\"plane\":0,\"members\":false},"
		+ "{\"name\":\"Near\",\"how\":\"rub it\",\"kind\":\"jewellery\",\"x\":3010,\"y\":3020,\"plane\":0,\"members\":true},"
		+ "{\"name\":\"Also near\",\"how\":\"h\",\"kind\":\"other\",\"x\":2980,\"y\":3000,\"plane\":0,\"members\":true},"
		+ "{\"name\":\"Aardvark tie\",\"how\":\"h\",\"kind\":\"other\",\"x\":3020,\"y\":3000,\"plane\":0,\"members\":true}"
		+ "]";

	@Test
	public void nearestFirstThenByName()
	{
		List<RouteStep> steps = advisor(THREE).suggest(new WorldPoint(3000, 3000, 0), 3);
		assertEquals(3, steps.size());
		assertEquals("Aardvark tie", steps.get(0).getTeleport().getName());
		assertEquals("Also near", steps.get(1).getTeleport().getName());
		assertEquals("Near", steps.get(2).getTeleport().getName());
		assertEquals(20, steps.get(0).getDistance());
	}

	@Test
	public void stepDescribesTheWalkFromTheTeleport()
	{
		RouteStep near = advisor(THREE).suggest(new WorldPoint(3000, 3000, 0), 4).get(2);
		assertEquals("Near (rub it), then about 20 tiles south-west", near.describe());
	}

	@Test
	public void stepOnTopOfTheTargetSaysSo()
	{
		RouteStep step = advisor(THREE).suggest(new WorldPoint(3011, 3021, 0), 1).get(0);
		assertEquals("Near (rub it), right there", step.describe());
	}

	@Test
	public void emptyWhenNoTargetOrNoTeleports()
	{
		assertTrue(advisor(THREE).suggest(null, 3).isEmpty());
		assertTrue(advisor("[]").suggest(new WorldPoint(1, 1, 0), 3).isEmpty());
	}
}
