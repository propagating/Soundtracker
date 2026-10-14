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
import com.google.gson.JsonParseException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/** Loads the bundled teleport list; missing or broken data leaves it empty rather than failing. */
@Slf4j
public class TeleportStore
{
	private final Gson gson;
	private final String resourcePath;
	private volatile List<Teleport> teleports = Collections.emptyList();

	public TeleportStore(Gson gson, String resourcePath)
	{
		this.gson = gson;
		this.resourcePath = resourcePath;
	}

	/** Blocking file IO: call off the client thread. */
	public void load()
	{
		try (InputStream in = getClass().getResourceAsStream(resourcePath))
		{
			if (in == null)
			{
				log.warn("soundtracker: {} not found; no teleport advice", resourcePath);
				return;
			}
			load(new InputStreamReader(in, StandardCharsets.UTF_8));
		}
		catch (Exception e)
		{
			log.warn("soundtracker: failed to read {}", resourcePath, e);
		}
	}

	public void load(Reader reader)
	{
		List<Teleport> out = new ArrayList<>();
		try
		{
			Teleport[] rows = gson.fromJson(reader, Teleport[].class);
			if (rows != null)
			{
				for (Teleport t : rows)
				{
					if (t != null && t.getName() != null)
					{
						out.add(t);
					}
				}
			}
		}
		catch (JsonParseException e)
		{
			out.clear();
			log.warn("soundtracker: teleports.json is malformed; ignoring it", e);
		}
		teleports = Collections.unmodifiableList(out);
	}

	public List<Teleport> list()
	{
		return teleports;
	}
}
