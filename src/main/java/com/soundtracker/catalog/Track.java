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
package com.soundtracker.catalog;

import lombok.Builder;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/**
 * One music track as the panel sees it: the game's own row plus whatever the wiki adds.
 * Immutable; {@link TrackCatalog} publishes a fresh list whenever an unlock bit flips.
 */
@Value
@Builder(toBuilder = true)
public class Track
{
	String name;
	String sortName;
	/** The in-game right-click hint; empty string when the row has none. */
	String hint;
	/** Track (midi) id; joins to the wiki's cacheid. -1 when unknown. */
	int midiId;
	/** Player variable holding the unlock bit; -1 when the row has none. */
	int varp;
	/** Bit within {@link #varp}; -1 when the row has none. */
	int bit;
	boolean unlocked;
	boolean holiday;
	/** Unlocked for everyone on creation; always shown unlocked. */
	boolean automatic;
	/** Never null; {@link TrackEnrichment#EMPTY} when the wiki has nothing. */
	TrackEnrichment enrichment;

	public boolean countsForCape()
	{
		return !holiday;
	}

	public boolean hasMap()
	{
		return enrichment.getMap() != null;
	}

	/** True when the map point is the location page's pin rather than the track's own. */
	public boolean isMapApprox()
	{
		return Boolean.TRUE.equals(enrichment.getMapApprox());
	}

	/** The unlock spot as a world point, or null when no map point is known. */
	public WorldPoint mapPoint()
	{
		if (!hasMap())
		{
			return null;
		}
		TrackEnrichment.MapPoint m = enrichment.getMap();
		return new WorldPoint(m.getX(), m.getY(), m.getPlane());
	}

	/** True when a Treasure Trails step (Cecilia in Falador Park) can ask the player to play this track. */
	public boolean isClueTrack()
	{
		return enrichment.getClueTier() != null;
	}
}
