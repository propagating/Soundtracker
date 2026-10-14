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
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TeleportStoreTest
{
	private static final String FIXTURE = "/com/soundtracker/teleports-fixture.json";

	private TeleportStore loaded()
	{
		TeleportStore store = new TeleportStore(new Gson(), FIXTURE);
		store.load();
		return store;
	}

	@Test
	public void loadsNamedRowsOnly()
	{
		assertEquals(2, loaded().list().size());
		assertEquals("Falador Teleport", loaded().list().get(0).getName());
	}

	@Test
	public void teleportExposesItsWorldPoint()
	{
		Teleport t = loaded().list().get(1);
		assertEquals(new WorldPoint(3469, 3431, 0), t.point());
		assertEquals("fairy-ring", t.getKind());
		assertTrue(t.isMembers());
	}

	@Test
	public void missingOrMalformedYieldsEmptyList()
	{
		TeleportStore missing = new TeleportStore(new Gson(), "/com/soundtracker/nope.json");
		missing.load();
		assertTrue(missing.list().isEmpty());
		TeleportStore bad = new TeleportStore(new Gson(), FIXTURE);
		bad.load(new StringReader("[{\"name\": "));
		assertTrue(bad.list().isEmpty());
	}

	@Test
	public void listIsUnmodifiable()
	{
		try
		{
			loaded().list().clear();
			throw new AssertionError("expected UnsupportedOperationException");
		}
		catch (UnsupportedOperationException expected)
		{
			// pass
		}
	}
}
