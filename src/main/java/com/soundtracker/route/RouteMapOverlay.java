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

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.worldmap.WorldMapOverlay;

/** A line on the open world map from the player to the track's unlock spot. */
public class RouteMapOverlay extends Overlay
{
	private static final BasicStroke LINE = new BasicStroke(2f);
	private static final int TARGET_RADIUS = 5;

	private final Client client;
	private final WorldMapOverlay worldMapOverlay;
	private final RouteTarget routeTarget;
	private final PlayerTracker playerTracker;

	public RouteMapOverlay(Client client, WorldMapOverlay worldMapOverlay, RouteTarget routeTarget,
		PlayerTracker playerTracker)
	{
		this.client = client;
		this.worldMapOverlay = worldMapOverlay;
		this.routeTarget = routeTarget;
		this.playerTracker = playerTracker;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.MANUAL);
		setPriority(PRIORITY_HIGH);
		drawAfterInterface(InterfaceID.WORLDMAP);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		WorldPoint target = routeTarget.target();
		WorldPoint player = playerTracker.last();
		if (target == null || player == null)
		{
			return null;
		}
		Widget map = client.getWidget(InterfaceID.Worldmap.MAP_CONTAINER);
		if (map == null || map.isHidden())
		{
			return null;
		}
		Point from = worldMapOverlay.mapWorldPointToGraphicsPoint(player);
		Point to = worldMapOverlay.mapWorldPointToGraphicsPoint(target);
		if (from == null || to == null)
		{
			return null;
		}
		Rectangle bounds = map.getBounds();
		graphics.setClip(bounds);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setStroke(LINE);
		graphics.setColor(ColorScheme.BRAND_ORANGE);
		graphics.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
		graphics.drawOval(to.getX() - TARGET_RADIUS, to.getY() - TARGET_RADIUS, TARGET_RADIUS * 2, TARGET_RADIUS * 2);
		return null;
	}
}
