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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PlayerTrackerTest
{
	@Mock
	private Client client;
	@Mock
	private Player player;

	private PlayerTracker tracker;
	private final List<WorldPoint> seen = new ArrayList<>();

	@Before
	public void setUp()
	{
		tracker = new PlayerTracker(client);
		tracker.addListener(seen::add);
	}

	@Test
	public void publishesOnlyWhenThePositionChanges()
	{
		when(client.getLocalPlayer()).thenReturn(player);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1, 1, 0), new WorldPoint(1, 1, 0), new WorldPoint(2, 1, 0));
		tracker.onGameTick();
		tracker.onGameTick();
		tracker.onGameTick();
		assertEquals(Arrays.asList(new WorldPoint(1, 1, 0), new WorldPoint(2, 1, 0)), seen);
		assertEquals(new WorldPoint(2, 1, 0), tracker.last());
	}

	@Test
	public void noPlayerPublishesNullOnceAfterAPosition()
	{
		when(client.getLocalPlayer()).thenReturn(player, (Player) null, (Player) null);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(5, 5, 0));
		tracker.onGameTick();
		tracker.onGameTick();
		tracker.onGameTick();
		assertEquals(Arrays.asList(new WorldPoint(5, 5, 0), null), seen);
		assertNull(tracker.last());
	}

	@Test
	public void resetForgetsWithoutPublishing()
	{
		when(client.getLocalPlayer()).thenReturn(player);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(5, 5, 0));
		tracker.onGameTick();
		tracker.reset();
		assertNull(tracker.last());
		assertEquals(1, seen.size());
		tracker.onGameTick();
		assertEquals(2, seen.size());
	}
}
