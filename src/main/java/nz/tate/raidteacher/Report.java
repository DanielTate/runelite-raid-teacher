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

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.runelite.client.RuneLiteProperties;
import net.runelite.client.config.ConfigManager;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Raid;

/**
 * A problem report for the attack played last: the details someone fixing it needs (every ID,
 * the settings, the client), as text to paste and as a link that opens
 * GitHub's issue form already filled in.
 */
final class Report
{
	/** Keep in step with runelite-plugin.properties. */
	static final String VERSION = "1.0";
	static final String REPO = "https://github.com/DanielTate/runelite-raid-teacher";
	private static final String FORM = REPO + "/issues/new?template=wrong-attack.yml";

	private Report()
	{
	}

	/** The details as plain text; without an attack, just the plugin, client and settings. */
	static String details(List<Raid> raids, Boss boss, Attack attack, Boss spawned, RaidTeacherConfig config,
		ConfigManager configManager)
	{
		StringBuilder text = new StringBuilder();
		text.append("Raid Teacher ").append(VERSION).append(", RuneLite ").append(RuneLiteProperties.getVersion())
			.append(", ").append(System.getProperty("os.name")).append('\n');
		if (boss != null && attack != null)
		{
			int npc = attack.npc != -1 ? attack.npc : boss.npc;
			int idle = attack.npc != -1 ? attack.idle : boss.idle;
			text.append("Raid: ").append(raidOf(raids, boss)).append('\n')
				.append("Boss: ").append(boss.name).append(" (NPC ").append(npc).append(")\n")
				.append("Attack: ").append(attack.name).append('\n');
			if (attack.olm != null)
			{
				text.append("Olm routine: ").append(attack.olm.name()).append('\n');
			}
			else
			{
				text.append("Idle: ").append(id(idle)).append('\n')
					.append("Animation: ").append(id(attack.animation)).append('\n')
					.append("Projectile: ").append(id(attack.projectile)).append('\n')
					.append("Impact: ").append(id(attack.impact)).append('\n')
					.append("Release: ").append(attack.release).append(" ticks")
					.append(attack.tiles != null ? ", " + attack.tiles.length + " tiles" : "").append('\n');
			}
			text.append("Spawned: ").append(spawned == boss ? "yes" : "no").append('\n');
		}
		else
		{
			text.append("No attack played yet\n");
		}
		text.append("Settings: captions ").append(onOff(config.captions()))
			.append(", show the room ").append(onOff(config.showRoom()))
			.append(", grey out ").append(onOff(config.greyWorld()))
			.append(", GPU ").append(onOff(plugin(configManager, "gpuplugin")))
			.append(", 117 HD ").append(onOff(plugin(configManager, "hdplugin"))).append('\n');
		return text.toString();
	}

	/** GitHub's issue form, with the raid, boss, attack and details filled in. */
	static String link(List<Raid> raids, Boss boss, Attack attack, String details)
	{
		StringBuilder url = new StringBuilder(FORM);
		if (boss != null && attack != null)
		{
			url.append("&raid=").append(encode(raidOf(raids, boss)))
				.append("&boss=").append(encode(boss.name))
				.append("&attack=").append(encode(attack.name));
		}
		url.append("&details=").append(encode(details));
		return url.toString();
	}

	private static String raidOf(List<Raid> raids, Boss boss)
	{
		for (Raid raid : raids)
		{
			if (raid.bosses.contains(boss))
			{
				return raid.name;
			}
		}
		return "?";
	}

	private static String id(int id)
	{
		return id == -1 ? "none" : String.valueOf(id);
	}

	private static boolean plugin(ConfigManager configManager, String key)
	{
		return Boolean.parseBoolean(configManager.getConfiguration("runelite", key));
	}

	private static String onOff(boolean on)
	{
		return on ? "on" : "off";
	}

	private static String encode(String text)
	{
		return URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
	}
}
