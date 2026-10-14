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
import com.soundtracker.map.TrackMapMarker;
import net.runelite.api.Client;
import net.runelite.api.coords.WorldPoint;

/**
 * The unlock spot the player is currently being guided to, and everything hung off it:
 * the world-map marker, the in-game hint arrow, and the Shortest Path hand-off.
 * Client thread only.
 */
public class RouteTarget
{
	/** The game only draws a hint arrow for nearby tiles; beyond this we keep it off. */
	static final int HINT_ARROW_RANGE = 100;

	private final Client client;
	private final TrackMapMarker marker;
	private final ShortestPathBridge bridge;
	private final SoundtrackerConfig config;

	private WorldPoint target;
	private boolean arrowShown;

	public RouteTarget(Client client, TrackMapMarker marker, ShortestPathBridge bridge,
		SoundtrackerConfig config)
	{
		this.client = client;
		this.marker = marker;
		this.bridge = bridge;
		this.config = config;
	}

	/** Replaces any earlier target; a track with no map point leaves no target at all. */
	public void set(Track track)
	{
		clear();
		WorldPoint point = track.mapPoint();
		if (point == null)
		{
			return;
		}
		target = point;
		if (config.autoMarkOnOpen())
		{
			marker.show(track);
		}
		if (config.autoRoute() && bridge.isAvailable())
		{
			bridge.sendTarget(target);
		}
	}

	/** Drops the target; the bridge hears about it only when there was one to drop. */
	public void clear()
	{
		hideArrow();
		if (target != null)
		{
			bridge.clear();
			target = null;
		}
	}

	public WorldPoint target()
	{
		return target;
	}

	/** Called with each new player position; shows the hint arrow only when it would be drawn. */
	public void onPlayerMoved(WorldPoint player)
	{
		if (target == null || player == null || !config.hintArrow())
		{
			hideArrow();
			return;
		}
		boolean near = player.getPlane() == target.getPlane()
			&& Heading.distance(player, target) <= HINT_ARROW_RANGE;
		if (near && !arrowShown)
		{
			client.setHintArrow(target);
			arrowShown = true;
		}
		else if (!near)
		{
			hideArrow();
		}
	}

	/** The Route button: hand the current target to Shortest Path if it is enabled. */
	public void route()
	{
		if (target != null && bridge.isAvailable())
		{
			bridge.sendTarget(target);
		}
	}

	private void hideArrow()
	{
		if (arrowShown)
		{
			client.clearHintArrow();
			arrowShown = false;
		}
	}
}
