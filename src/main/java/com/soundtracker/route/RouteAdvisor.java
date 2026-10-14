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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.runelite.api.coords.WorldPoint;

/** Ranks the bundled teleports by how close they land to a target. Pure; safe on any thread. */
public class RouteAdvisor
{
	private final TeleportStore store;

	public RouteAdvisor(TeleportStore store)
	{
		this.store = store;
	}

	/** The {@code n} teleports landing nearest {@code target}, ties by name; empty for no target. */
	public List<RouteStep> suggest(WorldPoint target, int n)
	{
		if (target == null || n <= 0)
		{
			return Collections.emptyList();
		}
		List<RouteStep> steps = new ArrayList<>();
		for (Teleport t : store.list())
		{
			WorldPoint p = t.point();
			steps.add(new RouteStep(t, Heading.distance(p, target), Heading.compass(p, target)));
		}
		steps.sort(Comparator.comparingInt(RouteStep::getDistance)
			.thenComparing(s -> s.getTeleport().getName(), String.CASE_INSENSITIVE_ORDER));
		return steps.size() > n ? new ArrayList<>(steps.subList(0, n)) : steps;
	}
}
