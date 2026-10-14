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

import java.util.Arrays;
import java.util.Collections;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ShortestPathBridgeTest
{
	@Mock
	private PluginManager pluginManager;
	@Mock
	private EventBus eventBus;
	@Mock
	private Plugin shortestPath;
	@Mock
	private Plugin other;

	private ShortestPathBridge bridge()
	{
		return new ShortestPathBridge(pluginManager, eventBus);
	}

	@Test
	public void availableWhenTheNamedPluginIsEnabled()
	{
		when(shortestPath.getName()).thenReturn("Shortest Path");
		lenient().when(other.getName()).thenReturn("Other");
		when(pluginManager.getPlugins()).thenReturn(Arrays.asList(other, shortestPath));
		when(pluginManager.isPluginEnabled(shortestPath)).thenReturn(true);
		assertTrue(bridge().isAvailable());
	}

	@Test
	public void notAvailableWhenDisabledOrAbsent()
	{
		when(shortestPath.getName()).thenReturn("Shortest Path");
		when(pluginManager.getPlugins()).thenReturn(Collections.singletonList(shortestPath));
		when(pluginManager.isPluginEnabled(shortestPath)).thenReturn(false);
		assertFalse(bridge().isAvailable());
		when(pluginManager.getPlugins()).thenReturn(Collections.emptyList());
		assertFalse(bridge().isAvailable());
	}

	@Test
	public void sendTargetPostsAPathMessage()
	{
		bridge().sendTarget(new WorldPoint(3010, 3486, 0));
		ArgumentCaptor<Object> msg = ArgumentCaptor.forClass(Object.class);
		verify(eventBus).post(msg.capture());
		PluginMessage m = (PluginMessage) msg.getValue();
		assertEquals("shortestpath", m.getNamespace());
		assertEquals("path", m.getName());
		assertEquals(new WorldPoint(3010, 3486, 0), m.getData().get("target"));
	}

	@Test
	public void clearPostsOnlyAfterASend()
	{
		ShortestPathBridge b = bridge();
		b.clear();
		verify(eventBus, never()).post(any());
		b.sendTarget(new WorldPoint(1, 2, 0));
		b.clear();
		b.clear();
		ArgumentCaptor<Object> msg = ArgumentCaptor.forClass(Object.class);
		verify(eventBus, times(2)).post(msg.capture());
		assertEquals("clear", ((PluginMessage) msg.getAllValues().get(1)).getName());
	}
}
