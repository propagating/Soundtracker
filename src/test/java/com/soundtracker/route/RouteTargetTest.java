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

import com.soundtracker.SoundtrackerConfig;
import com.soundtracker.catalog.Track;
import com.soundtracker.catalog.TrackEnrichment;
import com.soundtracker.map.TrackMapMarker;
import net.runelite.api.Client;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RouteTargetTest
{
	private static final WorldPoint SPOT = new WorldPoint(3010, 3486, 0);

	@Mock
	private Client client;
	@Mock
	private TrackMapMarker marker;
	@Mock
	private ShortestPathBridge bridge;
	@Mock
	private SoundtrackerConfig config;

	private RouteTarget target;

	private static Track track(boolean withMap)
	{
		TrackEnrichment.TrackEnrichmentBuilder e = TrackEnrichment.builder();
		if (withMap)
		{
			e.map(TrackEnrichment.MapPoint.builder().x(SPOT.getX()).y(SPOT.getY()).plane(0).build());
		}
		return Track.builder().name("Alone").sortName("Alone").hint("").midiId(102).varp(-1).bit(-1)
			.unlocked(false).holiday(false).automatic(false).enrichment(e.build()).build();
	}

	@Before
	public void setUp()
	{
		lenient().when(config.autoMarkOnOpen()).thenReturn(true);
		lenient().when(config.hintArrow()).thenReturn(true);
		lenient().when(config.autoRoute()).thenReturn(false);
		target = new RouteTarget(client, marker, bridge, config);
	}

	@Test
	public void setMarksTheMapAndRemembersTheTarget()
	{
		target.set(track(true));
		assertEquals(SPOT, target.target());
		verify(marker).show(any(Track.class));
		verify(bridge, never()).sendTarget(any());
	}

	@Test
	public void setWithoutMapClearsAndStaysEmpty()
	{
		target.set(track(true));
		target.set(track(false));
		assertNull(target.target());
		verify(marker, times(1)).show(any(Track.class));
	}

	@Test
	public void autoRouteSendsOnlyWhenShortestPathIsAvailable()
	{
		when(config.autoRoute()).thenReturn(true);
		when(bridge.isAvailable()).thenReturn(false, true);
		target.set(track(true));
		verify(bridge, never()).sendTarget(any());
		target.set(track(true));
		verify(bridge).sendTarget(SPOT);
	}

	@Test
	public void hintArrowOnlyWhenNearOnTheSameFloor()
	{
		target.set(track(true));
		target.onPlayerMoved(new WorldPoint(3500, 3500, 0));
		verify(client, never()).setHintArrow(any(WorldPoint.class));
		target.onPlayerMoved(new WorldPoint(3050, 3450, 0));
		verify(client).setHintArrow(SPOT);
		target.onPlayerMoved(new WorldPoint(3050, 3450, 1));
		verify(client).clearHintArrow();
	}

	@Test
	public void hintArrowRespectsTheConfig()
	{
		when(config.hintArrow()).thenReturn(false);
		target.set(track(true));
		target.onPlayerMoved(SPOT);
		verify(client, never()).setHintArrow(any(WorldPoint.class));
	}

	@Test
	public void clearRemovesArrowAndTellsTheBridge()
	{
		target.set(track(true));
		target.onPlayerMoved(SPOT);
		target.clear();
		verify(client).clearHintArrow();
		verify(bridge).clear();
		assertNull(target.target());
		target.clear();
		verify(client, times(1)).clearHintArrow();
	}

	@Test
	public void routeSendsTheCurrentTargetOnDemand()
	{
		when(bridge.isAvailable()).thenReturn(true);
		target.route();
		verify(bridge, never()).sendTarget(any());
		target.set(track(true));
		target.route();
		verify(bridge).sendTarget(SPOT);
	}
}
