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
package com.soundtracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(SoundtrackerConfig.GROUP)
public interface SoundtrackerConfig extends Config
{
	String GROUP = "soundtracker";

	@ConfigItem(
		keyName = "showHolidayTracks",
		name = "Show holiday tracks",
		description = "List holiday event tracks. They are never counted toward the music cape.",
		position = 1
	)
	default boolean showHolidayTracks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideUnlocked",
		name = "Start on locked tracks",
		description = "Open the panel with the filter already set to locked tracks only",
		position = 2
	)
	default boolean hideUnlocked()
	{
		return false;
	}

	@ConfigItem(
		keyName = "autoMarkOnOpen",
		name = "Mark map when opening a track",
		description = "Put the track's marker on the world map as soon as its page opens",
		position = 3
	)
	default boolean autoMarkOnOpen()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hintArrow",
		name = "Hint arrow when close",
		description = "Show the in-game hint arrow once the open track's location is within 100 tiles of you",
		position = 4
	)
	default boolean hintArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoRoute",
		name = "Route automatically with Shortest Path",
		description = "When the Shortest Path plugin is enabled, send it the track's location as soon as its page opens",
		position = 5
	)
	default boolean autoRoute()
	{
		return false;
	}
}
