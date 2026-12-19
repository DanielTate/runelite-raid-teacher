/*
 * Copyright (c) 2026, dan <dan@tate.nz>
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
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package nz.tate.raidteacher;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(RaidTeacherConfig.GROUP)
public interface RaidTeacherConfig extends Config
{
	String GROUP = "raidteacher";

	@ConfigItem(
		keyName = "captions",
		name = "Captions",
		description = "Show what each attack does and what to do about it at the top of the screen",
		position = 0
	)
	default boolean captions()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showRoom",
		name = "Show the room",
		description = "Mark the boss's room on the ground around you: its edges, fixed spots and the tiles each attack lands on",
		position = 1
	)
	default boolean showRoom()
	{
		return true;
	}

	@ConfigItem(
		keyName = "greyWorld",
		name = "Grey out the world",
		description = "While a boss is shown, dim everything outside its room and hide other players and NPCs",
		position = 2
	)
	default boolean greyWorld()
	{
		return true;
	}

	// Only offered in developer mode for now (Dan): not part of a release yet.
	@ConfigItem(
		keyName = "visionImpaired",
		name = "I'm vision impaired (dev)",
		description = "Developer mode only: outlines Olm's attacks in their prayer's colour (red melee, green ranged, blue magic)",
		position = 3,
		hidden = true
	)
	default boolean visionImpaired()
	{
		return false;
	}
}
