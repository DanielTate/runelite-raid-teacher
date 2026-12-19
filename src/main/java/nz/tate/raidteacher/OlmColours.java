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

import java.awt.Color;
import java.util.Map;
import net.runelite.api.gameval.SpotanimID;

/**
 * Fixed high-contrast colours for Olm's projectiles. Colours follow the prayer that blocks the
 * attack (red melee, green ranged, blue magic) so the colour alone tells you what to pray.
 * Attacks that aren't prayed against use colours outside that set.
 */
final class OlmColours
{
	// OSRS packed HSL: 6 bits hue, 3 bits saturation, 7 bits lightness.
	static final int RED = 0;
	static final int ORANGE = 4;
	static final int MAGENTA = 53;
	static final int GREEN = 21;
	static final int BLUE = 42;
	static final int WHITE = -1;

	static final Map<Integer, Integer> PROJECTILES = Map.of(
		SpotanimID.OLM_FIREBREATH_TRAVEL, BLUE, // standard magic orb (green in game)
		SpotanimID.OLM_WEAK_MAGE_PROJ, BLUE, // purple sphere
		SpotanimID.OLM_GENERIC_RANGE_PROJ, GREEN, // standard ranged crystal
		SpotanimID.OLM_WEAK_RANGE_PROJ, GREEN, // green sphere
		SpotanimID.OLM_WEAK_MELEE_PROJ, RED, // red sphere
		SpotanimID.OLM_BURNWITHME_TRAVEL, ORANGE, // Deep Burn, moved off green
		SpotanimID.OLM_BURNWITHME_TRAVEL_PL, ORANGE,
		SpotanimID.OLM_ACID_SPIT, MAGENTA, // far from green so it isn't read as ranged
		SpotanimID.OLM_CRYSTAL_BOMB_TRAVEL, WHITE,
		SpotanimID.OLM_CRYSTALROCK_FALLING, WHITE
	);

	/** Screen colour for the outline drawn around a projectile with the given hue. */
	static Color outline(int hue)
	{
		switch (hue)
		{
			case RED:
				return new Color(255, 30, 30);
			case ORANGE:
				return new Color(255, 150, 0);
			case GREEN:
				return new Color(0, 230, 0);
			case BLUE:
				return new Color(30, 120, 255);
			case MAGENTA:
				return new Color(255, 0, 255);
			default:
				return Color.WHITE;
		}
	}

	private static final int MIN_LIGHTNESS = 60;

	private OlmColours()
	{
	}

	/** Recolours one packed HSL face colour, keeping its shading. Negative values are flags, left alone. */
	static int recolour(int hsl, int hue)
	{
		if (hsl < 0)
		{
			return hsl;
		}
		int lightness = Math.max(hsl & 0x7F, MIN_LIGHTNESS);
		if (hue == WHITE)
		{
			return Math.min(lightness + 30, 127);
		}
		return (hue << 10) | (7 << 7) | lightness;
	}
}
