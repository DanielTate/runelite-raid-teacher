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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.AnimationID;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prop;
import nz.tate.raidteacher.Catalogue.Raid;
import nz.tate.raidteacher.Catalogue.Role;
import nz.tate.raidteacher.Catalogue.Room;
import static nz.tate.raidteacher.Catalogue.mark;

/**
 * Each boss's room, by boss name, turned so the boss is north of the viewer. Sizes come from the
 * game's walkable tiles; boss spots and fixed features from open-source plugins and the wiki.
 * Where a boss stands outside the walkable floor (Olm in his wall, Zebak in the water) its tile
 * is past the room's edge. Rooms marked low confidence need checking in game.
 */
final class Rooms
{
	private static final Color SPOT = new Color(130, 190, 255);
	private static final Color SAFE = new Color(90, 220, 110);
	private static final Color PILLAR = new Color(225, 225, 225);
	private static final Map<String, Room> ROOMS = new HashMap<>();

	private Rooms()
	{
	}

	/** Gives each boss its room. */
	static void attach(List<Raid> raids)
	{
		for (Raid raid : raids)
		{
			for (Boss boss : raid.bosses)
			{
				boss.room(ROOMS.get(boss.name));
			}
		}
	}

	static
	{
		// CoX, medium confidence.
		ROOMS.put("Tekton", new Room(19, 16, 8, 8, 10, 3,
			mark("Anvil", 9, 12, 2, 2, SPOT),
			mark("Entrance (fire)", 9, 0, 2, 1, SPOT),
			mark("Smoke pillar", 16, 3, 1, 1, PILLAR),
			mark("Smoke pillar", 5, 2, 1, 1, PILLAR),
			mark("Smoke pillar", 5, 15, 1, 1, PILLAR),
			mark("Smoke pillar", 16, 15, 1, 1, PILLAR),
			mark("Smoke pillar", 17, 10, 1, 1, PILLAR)));
		// CoX, medium confidence.
		ROOMS.put("Vasa Nistirio", new Room(25, 23, 10, 9, 12, 4,
			mark("Crystal SW", 2, 1, 2, 2, SPOT),
			mark("Crystal NW", 2, 18, 2, 2, SPOT),
			mark("Crystal NE", 20, 18, 2, 2, SPOT),
			mark("Crystal SE", 20, 1, 2, 2, SPOT),
			mark("Entrance", 12, 0, 2, 1, SPOT),
			mark("Exit (blocked)", 12, 22, 2, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Vanguards", new Room(15, 19, 3, 13, 7, 4,
			mark("Vanguard", 11, 9, 3, 3, SPOT),
			mark("Vanguard", 3, 13, 3, 3, SPOT),
			mark("Vanguard", 3, 3, 3, 3, SPOT),
			mark("Entrance", 5, 0, 3, 1, SPOT),
			mark("Exit (crystal)", 5, 18, 1, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Vespula", new Room(15, 26, 8, 10, 8, 3,
			mark("Walkway (players)", 6, 0, 5, 18, SPOT),
			mark("Abyssal portal", 18, 9, 1, 1, SPOT),
			mark("Lux grub", 12, 7, 1, 1, SPOT),
			mark("Lux grub", 4, 9, 1, 1, SPOT),
			mark("Lux grub", 12, 15, 1, 1, SPOT),
			mark("Lux grub", 4, 15, 1, 1, SPOT),
			mark("Exit", 11, 25, 2, 1, SPOT)));
		// CoX, low confidence.
		ROOMS.put("Muttadiles", new Room(15, 21, 6, 10, 8, 3,
			mark("Large muttadile spawn", 13, 15, 5, 5, SPOT),
			mark("Meat tree", 0, 5, 1, 1, SPOT),
			mark("Entrance", 10, 0, 2, 1, SPOT),
			mark("Exit (crystal)", 7, 20, 1, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Guardians", new Room(15, 11, 3, 8, 5, 2,
			mark("Guardian (right)", 7, 8, 2, 2, SPOT),
			mark("Gap between guardians", 5, 8, 2, 3, SPOT),
			mark("Winding path in (south)", 5, 0, 1, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Lizardman shamans", new Room(22, 22, 13, 14, 9, 4,
			mark("Shaman", 4, 7, 3, 3, SPOT),
			mark("Shaman", 4, 14, 3, 3, SPOT),
			mark("Shaman", 14, 6, 3, 3, SPOT),
			mark("Entrance", 9, 0, 2, 1, SPOT),
			mark("Exit (blocked)", 9, 21, 2, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Ice demon", new Room(16, 11, 7, 9, 7, 2,
			mark("Brazier", 4, 10, 1, 1, SPOT),
			mark("Brazier", 6, 7, 1, 1, SPOT),
			mark("Brazier", 9, 7, 1, 1, SPOT),
			mark("Brazier", 11, 10, 1, 1, SPOT),
			mark("Entrance", 7, 0, 2, 1, SPOT),
			mark("Exit (behind demon)", 8, 10, 2, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Skeletal mystics", new Room(22, 21, 6, 11, 11, 2,
			mark("Mystic", 15, 9, 2, 2, SPOT),
			mark("Mystic", 18, 6, 2, 2, SPOT),
			mark("Mystic", 9, 5, 2, 2, SPOT),
			mark("Mystic", 1, 3, 2, 2, SPOT),
			mark("Mystic", 12, 6, 2, 2, SPOT),
			mark("Mark of power", 9, 19, 2, 2, SPOT),
			mark("Entrance", 11, 0, 2, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Deathly rangers", new Room(25, 25, 14, 23, 16, 20,
			mark("Rope", 12, 20, 9, 1, SPOT),
			mark("Far platform", 21, 17, 3, 7, SPOT),
			mark("Ranger nook", 14, 22, 3, 2, SPOT),
			mark("Mage nook", 15, 16, 3, 2, SPOT),
			mark("Entrance", 9, 0, 2, 1, SPOT),
			mark("Ranger 2", 16, 23, 1, 1, SPOT)));
		// CoX, medium confidence.
		ROOMS.put("Deathly mages", new Room(25, 25, 9, 8, 8, 4,
			mark("Rope", 4, 4, 9, 1, SPOT),
			mark("Far platform", 1, 1, 3, 7, SPOT),
			mark("Ranger nook", 8, 1, 3, 2, SPOT),
			mark("Mage nook", 7, 7, 3, 2, SPOT),
			mark("Entrance", 14, 24, 2, 1, SPOT),
			mark("Mage 2", 7, 8, 1, 1, SPOT)));
		// CoX, high confidence.
		ROOMS.put("Great Olm", new Room(18, 10, 6, 12, 9, 4,
			mark("Head", 6, 12, 5, 5, SPOT),
			mark("Left claw (melee, clenches)", 1, 12, 5, 5, SPOT),
			mark("Right claw (mage)", 11, 12, 5, 5, SPOT),
			mark("West alcove (he switches sides)", 1, -8, 15, 5, SPOT))
			// Olm's head and claws are objects in his wall (locs 29881, 29884, 29887), not NPCs:
			// their models and idles, centred on the middle of each 5 by 5 spot.
			.props(
				new Prop(new int[]{32523, 32522, 41459}, AnimationID.OLM_HEAD_IDLE_FRONT, 8, 14, Role.OLM_HEAD),
				new Prop(new int[]{32526, 32525}, AnimationID.OLM_HAND_LEFT_IDLE, 3, 14, Role.OLM_HAND),
				new Prop(new int[]{32516, 32517}, AnimationID.OLM_HAND_RIGHT_IDLE, 13, 14, Role.NONE)));
		// ToB, high confidence.
		ROOMS.put("Maiden", new Room(24, 28, 9, 20, 11, 14,
			mark("Nylo spawn N1", 21, 13, 2, 2, SPOT),
			mark("Nylo spawn N2", 21, 9, 2, 2, SPOT),
			mark("Nylo spawn N3", 21, 5, 2, 2, SPOT),
			mark("Nylo spawn N4", 21, 1, 2, 2, SPOT),
			mark("Nylo spawn S1", 1, 13, 2, 2, SPOT),
			mark("Nylo spawn S2", 1, 9, 2, 2, SPOT),
			mark("Nylo spawn S3", 1, 5, 2, 2, SPOT),
			mark("Nylo spawn S4", 1, 1, 2, 2, SPOT),
			mark("Entrance doorway", 9, 0, 6, 3, SPOT)));
		// ToB, high confidence.
		ROOMS.put("Pestilent Bloat", new Room(16, 16, 11, 11, 1, 1,
			mark("Centre pillar", 5, 5, 6, 6, PILLAR),
			mark("Track south", 0, 0, 16, 5, SPOT),
			mark("Track north", 0, 11, 16, 5, SPOT),
			mark("Track west", 0, 5, 5, 6, SPOT),
			mark("Track east", 11, 5, 5, 6, SPOT),
			mark("Entrance (west)", 0, 6, 1, 4, SPOT),
			mark("Exit (east)", 15, 6, 1, 4, SPOT)));
		// ToB, medium confidence.
		ROOMS.put("Nylocas waves", new Room(12, 12, 6, 21, 6, 4,
			mark("Pillar SW", 9, 9, 3, 3, PILLAR),
			mark("Pillar SE", -1, 9, 3, 3, PILLAR),
			mark("Pillar NW", 9, -1, 3, 3, PILLAR),
			mark("Pillar NE", -1, -1, 3, 3, PILLAR),
			mark("West lane", 12, 5, 9, 2, SPOT),
			mark("East lane", -9, 5, 9, 2, SPOT),
			mark("South lane", 5, 12, 2, 10, SPOT),
			mark("Entrance (north)", 4, -1, 4, 1, SPOT)));
		// ToB, high confidence.
		ROOMS.put("Nylocas Vasilias", new Room(12, 12, 4, 4, 6, 3,
			mark("Pillar SW", 9, 9, 3, 3, PILLAR),
			mark("Pillar SE", -1, 9, 3, 3, PILLAR),
			mark("Pillar NW", 9, -1, 3, 3, PILLAR),
			mark("Pillar NE", -1, -1, 3, 3, PILLAR),
			mark("West lane", 12, 5, 9, 2, SPOT),
			mark("East lane", -9, 5, 9, 2, SPOT),
			mark("South lane", 5, 12, 2, 10, SPOT),
			mark("Entrance (north)", 4, -1, 4, 1, SPOT)));
		// ToB, high confidence.
		ROOMS.put("Sotetseg", new Room(14, 26, 5, 18, 6, 8,
			mark("Maze", 0, 2, 14, 15, SPOT),
			mark("Start area", 0, 0, 14, 2, SPOT),
			mark("Entrance", 5, 0, 4, 1, SPOT)));
		// ToB, high confidence.
		ROOMS.put("Xarpus", new Room(15, 15, 5, 5, 7, 1,
			mark("Entrance (south)", 6, 0, 3, 1, SPOT),
			mark("Exit (north)", 6, 14, 3, 1, SPOT)));
		// ToB, medium confidence.
		ROOMS.put("Verzik Vitur (phase 1)", new Room(29, 20, 12, 12, 12, 8,
			mark("Pillar", 7, 3, 3, 3, PILLAR),
			mark("Pillar", 7, 9, 3, 3, PILLAR),
			mark("Pillar", 7, 15, 3, 3, PILLAR),
			mark("Pillar", 19, 3, 3, 3, PILLAR),
			mark("Pillar", 19, 9, 3, 3, PILLAR),
			mark("Pillar", 19, 15, 3, 3, PILLAR)));
		// ToB, medium confidence.
		ROOMS.put("Verzik Vitur (phase 2)", new Room(29, 20, 13, 13, 14, 9,
			mark("Pillar rubble (P1 pillars, gone)", 7, 3, 3, 15, PILLAR),
			mark("Pillar rubble (P1 pillars, gone)", 19, 3, 3, 15, PILLAR)));
		// ToB, low confidence.
		ROOMS.put("Verzik Vitur (phase 3)", new Room(29, 20, 11, 7, 14, 2));
		// ToA, medium confidence.
		ROOMS.put("Kephri", new Room(17, 16, 7, 6, 8, 4,
			mark("Dais", 6, 6, 5, 5, SPOT),
			mark("Entrance (east)", 7, 0, 3, 1, SPOT),
			mark("Swarm entry", 0, 11, 1, 1, SPOT),
			mark("Swarm entry", 16, 11, 1, 1, SPOT),
			mark("Swarm entry", 16, 3, 1, 1, SPOT),
			mark("Swarm entry", 13, 0, 1, 1, SPOT),
			mark("Swarm entry", 3, 0, 1, 1, SPOT),
			mark("Swarm entry", 0, 3, 1, 1, SPOT)));
		// ToA, low confidence.
		ROOMS.put("Kephri's scarabs", new Room(17, 16, 16, 11, 8, 4,
			mark("Dais", 6, 6, 5, 5, SPOT),
			mark("Entrance (east)", 7, 0, 3, 1, SPOT),
			mark("Swarm entry", 0, 11, 1, 1, SPOT),
			mark("Swarm entry", 16, 11, 1, 1, SPOT),
			mark("Swarm entry", 16, 3, 1, 1, SPOT),
			mark("Swarm entry", 13, 0, 1, 1, SPOT),
			mark("Swarm entry", 3, 0, 1, 1, SPOT),
			mark("Swarm entry", 0, 3, 1, 1, SPOT)));
		// ToA, medium confidence.
		ROOMS.put("Akkha", new Room(20, 20, 9, 9, 10, 6,
			mark("Quadrant", 10, 0, 10, 10, SPOT),
			mark("Quadrant", 10, 10, 10, 10, SPOT),
			mark("Quadrant", 0, 0, 10, 10, SPOT),
			mark("Quadrant", 0, 10, 10, 10, SPOT),
			mark("Entrance (west, over the gap)", 8, 0, 4, 1, SPOT)));
		// ToA, low confidence.
		ROOMS.put("Akkha's shadow", new Room(20, 20, 9, 9, 10, 6,
			mark("Quadrant", 10, 0, 10, 10, SPOT),
			mark("Quadrant", 10, 10, 10, 10, SPOT),
			mark("Quadrant", 0, 0, 10, 10, SPOT),
			mark("Quadrant", 0, 10, 10, 10, SPOT),
			mark("Entrance (west, over the gap)", 8, 0, 4, 1, SPOT)));
		// ToA, medium confidence.
		ROOMS.put("Zebak", new Room(17, 17, 4, 17, 8, 8,
			mark("Rock steps (blood clouds)", -3, 9, 3, 1, SPOT),
			mark("Rock steps (blood clouds)", 17, 9, 3, 1, SPOT),
			mark("Island east edge (blocked)", -1, -2, 19, 2, SPOT),
			mark("Water (Zebak)", -2, 17, 21, 9, SPOT)));
		// ToA, high confidence.
		ROOMS.put("Apmeken baboons", new Room(21, 17, 10, 16, 15, 8,
			mark("Apmeken statue", 9, 7, 3, 3, SPOT),
			mark("Hole", 2, 16, 1, 1, SPOT),
			mark("Hole", 10, 16, 1, 1, SPOT),
			mark("Hole", 18, 16, 1, 1, SPOT),
			mark("Hole", 2, 0, 1, 1, SPOT),
			mark("Hole", 10, 0, 1, 1, SPOT),
			mark("Hole", 18, 0, 1, 1, SPOT),
			mark("Vent", 2, 13, 1, 1, SPOT),
			mark("Vent", 3, 4, 1, 1, SPOT),
			mark("Vent", 18, 13, 1, 1, SPOT),
			mark("Vent", 19, 4, 1, 1, SPOT),
			mark("Entry (east)", 20, 7, 1, 3, SPOT),
			mark("Exit (west)", 0, 6, 1, 3, SPOT)));
		// ToA, medium confidence.
		ROOMS.put("Ba-Ba", new Room(15, 21, 5, 16, 7, 5,
			mark("Throne", 6, 21, 5, 4, SPOT),
			mark("Sarcophagus", 15, 5, 1, 1, SPOT),
			mark("Sarcophagus", 15, 10, 1, 1, SPOT),
			mark("Sarcophagus", 15, 15, 1, 1, SPOT),
			mark("Sarcophagus", 15, 20, 1, 1, SPOT),
			mark("Sarcophagus", -1, 5, 1, 1, SPOT),
			mark("Sarcophagus", -1, 10, 1, 1, SPOT),
			mark("Sarcophagus", -1, 15, 1, 1, SPOT),
			mark("Sarcophagus", -1, 20, 1, 1, SPOT),
			mark("Gap by the way in", 5, 0, 5, 3, SPOT),
			mark("Entrance passage (west)", 6, -3, 3, 3, SPOT)));
		// ToA, high confidence.
		ROOMS.put("Wardens: phase 1", new Room(23, 25, 10, 11, 11, 8,
			mark("Obelisk", 10, 11, 3, 3, SPOT),
			mark("Elidinis' alcove", 23, 10, 5, 5, SPOT),
			mark("Tumeken's alcove", -5, 10, 5, 5, SPOT),
			mark("Trough", 13, 14, 10, 1, SPOT),
			mark("Trough", 13, 12, 10, 1, SPOT),
			mark("Trough", 13, 10, 10, 1, SPOT),
			mark("Trough", 0, 14, 10, 1, SPOT),
			mark("Trough", 0, 12, 10, 1, SPOT),
			mark("Trough", 0, 10, 10, 1, SPOT),
			mark("Entrance (north)", 9, 0, 5, 1, SPOT)));
		// ToA, high confidence.
		ROOMS.put("Wardens: obelisk", new Room(23, 25, 10, 11, 11, 8,
			mark("Obelisk", 10, 11, 3, 3, SPOT),
			mark("Elidinis' alcove", 23, 10, 5, 5, SPOT),
			mark("Tumeken's alcove", -5, 10, 5, 5, SPOT),
			mark("Trough", 13, 14, 10, 1, SPOT),
			mark("Trough", 13, 12, 10, 1, SPOT),
			mark("Trough", 13, 10, 10, 1, SPOT),
			mark("Trough", 0, 14, 10, 1, SPOT),
			mark("Trough", 0, 12, 10, 1, SPOT),
			mark("Trough", 0, 10, 10, 1, SPOT),
			mark("Entrance (north)", 9, 0, 5, 1, SPOT)));
		// ToA, high confidence.
		ROOMS.put("Elidinis' Warden", new Room(25, 23, 10, 23, 12, 18,
			mark("Obelisk", 11, 10, 3, 3, SPOT),
			mark("Elidinis' alcove", 10, 23, 5, 5, SPOT),
			mark("Tumeken's alcove", 10, -5, 5, 5, SPOT),
			mark("Trough", 10, 13, 1, 10, SPOT),
			mark("Trough", 12, 13, 1, 10, SPOT),
			mark("Trough", 14, 13, 1, 10, SPOT),
			mark("Trough", 10, 0, 1, 10, SPOT),
			mark("Trough", 12, 0, 1, 10, SPOT),
			mark("Trough", 14, 0, 1, 10, SPOT),
			mark("Entrance (north)", 24, 9, 1, 5, SPOT)));
		// ToA, high confidence.
		ROOMS.put("Tumeken's Warden", new Room(25, 23, 10, 23, 12, 18,
			mark("Obelisk", 11, 10, 3, 3, SPOT),
			mark("Elidinis' alcove", 10, -5, 5, 5, SPOT),
			mark("Tumeken's alcove", 10, 23, 5, 5, SPOT),
			mark("Trough", 14, 0, 1, 10, SPOT),
			mark("Trough", 12, 0, 1, 10, SPOT),
			mark("Trough", 10, 0, 1, 10, SPOT),
			mark("Trough", 14, 13, 1, 10, SPOT),
			mark("Trough", 12, 13, 1, 10, SPOT),
			mark("Trough", 10, 13, 1, 10, SPOT),
			mark("Entrance (north)", 0, 9, 1, 5, SPOT)));
		// ToA, medium confidence.
		ROOMS.put("Wardens: phase 3", new Room(29, 31, 12, 13, 14, 6,
			mark("Warden platform / crater", 11, 13, 7, 5, SPOT),
			mark("Crater", 10, 18, 9, 1, SPOT),
			mark("Crater", 9, 19, 11, 1, SPOT),
			mark("Crater", 8, 20, 13, 1, SPOT),
			mark("Crater", 7, 21, 15, 1, SPOT),
			mark("Crater", 6, 22, 17, 1, SPOT),
			mark("Crater", 5, 23, 19, 1, SPOT),
			mark("Crater", 4, 24, 21, 3, SPOT),
			mark("Rubble rows (floor)", 0, 10, 29, 3, PILLAR)));
		// TFA, high confidence.
		ROOMS.put("Archive Guardian", new Room(27, 43, 11, 19, 13, 13,
			mark("Inert Guardian", 0, 27, 2, 2, SPOT),
			mark("Inert Guardian", 0, 14, 2, 2, SPOT),
			mark("Inert Guardian", 25, 27, 2, 2, SPOT),
			mark("Inert (vined)", 25, 14, 2, 2, SPOT)));
		// TFA, medium confidence.
		ROOMS.put("Ezekiel", new Room(9, 9, 3, 3, 4, 2));
		// TFA, medium confidence.
		ROOMS.put("Bork and Smorks", new Room(15, 15, 0, 10, 7, 3,
			mark("Smorks' cart", 6, 6, 3, 3, SPOT)));
		// TFA, medium confidence.
		ROOMS.put("Moia", new Room(17, 17, 7, 14, 8, 11,
			mark("Platform", 4, 4, 9, 9, SPOT),
			mark("Blink spot", 14, 7, 3, 3, SPOT),
			mark("Blink spot", 7, 0, 3, 3, SPOT),
			mark("Blink spot", 0, 7, 3, 3, SPOT)));
		// TFA, high confidence.
		ROOMS.put("Dreadnoth", new Room(15, 15, 5, 5, 7, 2));
		// TFA, medium confidence.
		ROOMS.put("The Dagon'hai", new Room(17, 19, 8, 15, 8, 4,
			mark("Cauldron", 7, 7, 3, 3, SPOT)));
		// TFA, high confidence.
		ROOMS.put("Xarth", new Room(15, 15, 6, 6, 7, 3,
			mark("Rubble pillar", 1, 9, 2, 2, PILLAR),
			mark("Rubble pillar", 5, 12, 2, 2, PILLAR),
			mark("Rubble pillar", 11, 9, 2, 2, PILLAR)));
		// TFA, medium confidence.
		ROOMS.put("Ocellus: phase 1", new Room(25, 25, 11, 11, 12, 5,
			mark("Bandos censer", 23, 23, 1, 1, SPOT),
			mark("Ancient censer", 1, 23, 1, 1, SPOT),
			mark("Armadyl censer", 1, 1, 1, 1, SPOT),
			mark("Saradomin censer", 23, 1, 1, 1, SPOT)));
		// TFA, medium confidence.
		ROOMS.put("Ocellus: phase 2", new Room(25, 25, 11, 11, 12, 5,
			mark("Bandos censer", 23, 23, 1, 1, SPOT),
			mark("Ancient censer", 1, 23, 1, 1, SPOT),
			mark("Armadyl censer", 1, 1, 1, 1, SPOT),
			mark("Saradomin censer", 23, 1, 1, 1, SPOT)));
		// TFA, medium confidence.
		ROOMS.put("Ocellus: phase 3", new Room(25, 25, 11, 11, 12, 5,
			mark("Bandos censer", 23, 23, 1, 1, SPOT),
			mark("Ancient censer", 1, 23, 1, 1, SPOT),
			mark("Armadyl censer", 1, 1, 1, 1, SPOT),
			mark("Saradomin censer", 23, 1, 1, 1, SPOT),
			mark("Chasm (P3)", 11, 14, 3, 11, SPOT),
			mark("Chasm (P3)", 11, 0, 3, 11, SPOT),
			mark("Chasm (P3)", 14, 11, 11, 3, SPOT),
			mark("Chasm (P3)", 0, 11, 11, 3, SPOT)));
		// TFA, low confidence.
		ROOMS.put("Ocellus: phase 4", new Room(25, 25, 11, 11, 12, 5,
			mark("Bandos censer", 23, 23, 1, 1, SPOT),
			mark("Ancient censer", 1, 23, 1, 1, SPOT),
			mark("Armadyl censer", 1, 1, 1, 1, SPOT),
			mark("Saradomin censer", 23, 1, 1, 1, SPOT),
			mark("Chasm (P3)", 11, 14, 3, 11, SPOT),
			mark("Chasm (P3)", 11, 0, 3, 11, SPOT),
			mark("Chasm (P3)", 14, 11, 11, 3, SPOT),
			mark("Chasm (P3)", 0, 11, 11, 3, SPOT)));
	}
}
