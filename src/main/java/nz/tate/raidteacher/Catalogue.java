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
import java.util.List;

/**
 * Every raid, its bosses and room monsters, and their attacks. The IDs are RuneLite's game
 * values (net.runelite.api.gameval); the captions are written from the OSRS wiki. Each raid's
 * data is in its own class (CoxCatalogue, TobCatalogue, ToaCatalogue).
 */
final class Catalogue
{
	private Catalogue()
	{
	}

	static List<Raid> raids()
	{
		List<Raid> raids = List.of(CoxCatalogue.raid(), TobCatalogue.raid(), ToaCatalogue.raid(), TfaCatalogue.raid());
		Rooms.attach(raids);
		return raids;
	}

	/** What the caption tells the viewer to pray, drawn in that prayer's colour. */
	enum Prayer
	{
		MELEE("Protect from Melee", new Color(230, 70, 60)),
		RANGED("Protect from Missiles", new Color(90, 200, 80)),
		MAGIC("Protect from Magic", new Color(80, 150, 255)),
		NONE(null, new Color(255, 200, 60));

		final String label;
		final Color colour;

		Prayer(String label, Color colour)
		{
			this.label = label;
			this.colour = colour;
		}
	}

	static final class Raid
	{
		final String name;
		final String shortName;
		final List<Boss> bosses;

		Raid(String name, String shortName, Boss... bosses)
		{
			this.name = name;
			this.shortName = shortName;
			this.bosses = List.of(bosses);
		}
	}

	static final class Boss
	{
		final String name;
		// The NPC whose model is drawn. Attacks can use another form of it (Attack.npc).
		final int npc;
		// Loops after each attack (and alone when an attack has no animation); -1 holds the
		// attack's last frame.
		final int idle;
		final List<Attack> attacks;
		// Drawn on the ground around the viewer; null where we don't know the room yet.
		Room room;

		Boss(String name, int npc, int idle, Attack... attacks)
		{
			this.name = name;
			this.npc = npc;
			this.idle = idle;
			this.attacks = List.of(attacks);
		}

		Boss room(Room room)
		{
			this.room = room;
			return this;
		}
	}

	/**
	 * A boss's room, turned so the boss is on the north side facing south. Tiles count from the
	 * room's south-west tile, x east and y north. The viewer stands on (viewerX, viewerY).
	 */
	static final class Room
	{
		final int width;
		final int depth;
		final int bossX;
		final int bossY;
		final int viewerX;
		final int viewerY;
		final List<Mark> marks;
		// Scenery models stood in the room: walls, or a boss built into it (Olm).
		List<Prop> props = List.of();

		Room(int width, int depth, int bossX, int bossY, int viewerX, int viewerY, Mark... marks)
		{
			this.width = width;
			this.depth = depth;
			this.bossX = bossX;
			this.bossY = bossY;
			this.viewerX = viewerX;
			this.viewerY = viewerY;
			this.marks = List.of(marks);
		}

		Room props(Prop... props)
		{
			this.props = List.of(props);
			return this;
		}
	}

	/** What a prop is to Olm's hand-made routines, which animate his hand and fire from his head. */
	enum Role
	{
		NONE,
		OLM_HEAD,
		OLM_HAND
	}

	/**
	 * A scenery model in a room, centred on tile (x, y), facing south, looping its animation.
	 * RuneLite can't look up an object's models, so they're copied from the game's definitions.
	 */
	static final class Prop
	{
		final int[] models;
		final int animation;
		final int x;
		final int y;
		final Role role;

		Prop(int[] models, int animation, int x, int y, Role role)
		{
			this.models = models;
			this.animation = animation;
			this.x = x;
			this.y = y;
			this.role = role;
		}
	}

	/** A fixed spot in a room worth showing: a pillar, a hand, a safe area. */
	static final class Mark
	{
		final String label;
		final int x;
		final int y;
		final int w;
		final int h;
		final Color colour;

		Mark(String label, int x, int y, int w, int h, Color colour)
		{
			this.label = label;
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.colour = colour;
		}
	}

	static Mark mark(String label, int x, int y, int w, int h, Color colour)
	{
		return new Mark(label, x, y, w, h, colour);
	}

	/**
	 * One attack: the boss plays {@link #animation}, then after {@link #release} ticks fires
	 * {@link #projectile} at the viewer (or at each of {@link #tiles} around them), and
	 * {@link #impact} plays on the viewer when it lands. Any of them can be left out (-1).
	 * Olm's attacks are choreographed by hand in OlmDemo instead ({@link #olm}).
	 */
	static final class Attack
	{
		final String name;
		final Prayer prayer;
		// What the attack does, one sentence.
		final String does;
		// How to deal with it, one short sentence.
		final String tip;

		int npc = -1;
		int idle = -1;
		int animation = -1;
		int projectile = -1;
		int impact = -1;
		int release = 1;
		int[][] tiles;
		// How the attack's tiles are marked on the ground: yellow unless set.
		Color tileColour = new Color(255, 210, 60);
		OlmDemo.Demo olm;

		Attack(String name, Prayer prayer, String does, String tip)
		{
			this.name = name;
			this.prayer = prayer;
			this.does = does;
			this.tip = tip;
		}

		/** The boss's animation for this attack. */
		Attack anim(int animation)
		{
			this.animation = animation;
			return this;
		}

		/** Projectile from the boss to the viewer. */
		Attack proj(int projectile)
		{
			this.projectile = projectile;
			return this;
		}

		/** Spot animation on the viewer when the projectile lands (or straight away without one). */
		Attack impact(int impact)
		{
			this.impact = impact;
			return this;
		}

		/** Ticks from the start of the animation to the projectile leaving (default 1). */
		Attack release(int ticks)
		{
			this.release = ticks;
			return this;
		}

		/** Fire the projectile at these tiles, as {dx, dy} from the viewer, instead of at them. */
		Attack tiles(int[]... offsets)
		{
			this.tiles = offsets;
			return this;
		}

		/** The colour the attack's tiles are marked in (green for acid, say). */
		Attack tileColour(Color colour)
		{
			this.tileColour = colour;
			return this;
		}

		/** Draw another form of the boss for this attack (Vanguards, Verzik's phases). */
		Attack npc(int npc, int idle)
		{
			this.npc = npc;
			this.idle = idle;
			return this;
		}

		Attack olm(OlmDemo.Demo demo)
		{
			this.olm = demo;
			return this;
		}
	}

	static Attack attack(String name, Prayer prayer, String does, String tip)
	{
		return new Attack(name, prayer, does, tip);
	}
}
