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

import static nz.tate.raidteacher.Catalogue.attack;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prayer;
import nz.tate.raidteacher.Catalogue.Raid;
import nz.tate.raidteacher.OlmDemo.Demo;

/** Chambers of Xeric. */
final class CoxCatalogue
{
	private CoxCatalogue()
	{
	}

	static Raid raid()
	{
		return new Raid("Chambers of Xeric", "CoX",
			tekton(),
			vasa(),
			vanguards(),
			vespula(),
			muttadiles(),
			guardians(),
			shamans(),
			iceDemon(),
			mystics(),
			deathlyRanger(),
			deathlyMage(),
			olm());
	}

	static Boss tekton()
	{
		return new Boss("Tekton", NpcID.RAIDS_TEKTON_FIGHTING_STANDARD, AnimationID.TEKTON_READY,
			attack("Stab", Prayer.MELEE, "A hard-hitting stab with his hammer.",
				"Pray Melee, or step out of reach as he swings.")
				.anim(AnimationID.TEKTON_ATTACK_STAB),
			attack("Slash", Prayer.MELEE, "A wide slash with his hammer.",
				"Pray Melee, and lower his Defence early so he's easier to hit.")
				.anim(AnimationID.TEKTON_SLASH),
			attack("Crush", Prayer.MELEE, "An overhead hammer smash.",
				"Pray Melee, and stand where he isn't facing.")
				.anim(AnimationID.TEKTON_HAMMER_CRUSH),
			attack("Anvil", Prayer.NONE, "He heals at his anvil while sparks fly at each player.",
				"Move two tiles when the sparks fly.")
				.npc(NpcID.RAIDS_TEKTON_HAMMERING, AnimationID.TEKTON_SPAWN)
				.anim(AnimationID.TEKTON_IDLE_TRANSITION_TO_ANVIL),
			attack("Enraged", Prayer.MELEE, "After the anvil he's enraged: he hits harder and is harder to hit.",
				"Keep praying Melee and finish him quickly.")
				.npc(NpcID.RAIDS_TEKTON_FIGHTING_ENRAGED, AnimationID.TEKTON_READY_ENRAGED)
				.anim(AnimationID.TEKTON_HAMMER_CRUSH_ENRAGED));
	}

	static Boss vasa()
	{
		return new Boss("Vasa Nistirio", NpcID.RAIDS_VASANISTIRIO_WALKING, AnimationID.VASA_IDLE,
			attack("Boulder", Prayer.RANGED, "He throws a boulder that hits the tiles around where you stood.",
				"Pray Missiles and keep moving between throws.")
				.anim(AnimationID.VASA_ATTACK)
				.proj(SpotanimID.RAIDS_VASANISTIRIO_RANGE_TRAVEL)
				.impact(SpotanimID.RAIDS_VASANISTIRIO_RANGE_IMPACT)
				.release(2),
			// VASA_STUN_SPAWN picked from its name; not sure it's the teleport attack.
			attack("Teleport", Prayer.MAGIC, "He pulls players next to him, stuns them so they can't pray, then blasts them.",
				"In a team, run next to him with Protect from Magic to share the damage.")
				.anim(AnimationID.VASA_STUN_SPAWN)
				.proj(SpotanimID.RAIDS_VASANISTIRIO_MAGIC_TRAVEL)
				.impact(SpotanimID.RAIDS_VASANISTIRIO_MAGIC_IMPACT)
				.release(3),
			attack("Crystal heal", Prayer.NONE, "He walks to a glowing crystal and heals from it; he can't be hurt meanwhile.",
				"Break the crystal with a stab weapon before he finishes.")
				.npc(NpcID.RAIDS_VASANISTIRIO_HEALING, AnimationID.VASA_HEAL_IDLE)
				.anim(AnimationID.VASA_HEAL_SPAWN),
			// The stomp has no animation of its own; it happens while he walks.
			attack("Stomp", Prayer.NONE, "Standing under him gets you stomped over and over.",
				"Don't stand underneath him.")
				.anim(AnimationID.VASA_WALK));
	}

	static Boss vanguards()
	{
		return new Boss("Vanguards", NpcID.RAIDS_VANGUARD_MELEE, AnimationID.VANGUARD_IDLE_MELEE,
			attack("Melee", Prayer.MELEE, "The melee one (tentacles raised) hits you three times in a row.",
				"Pray Melee and attack it with Magic.")
				.npc(NpcID.RAIDS_VANGUARD_MELEE, AnimationID.VANGUARD_IDLE_MELEE)
				.anim(AnimationID.VANGUARD_ATTACK_MELEE),
			attack("Ranged", Prayer.RANGED, "The ranged one (holding rocks) throws three rocks: one at you, two nearby.",
				"Pray Missiles and attack it with Melee.")
				.npc(NpcID.RAIDS_VANGUARD_RANGED, AnimationID.VANGUARD_IDLE_RANGED)
				.anim(AnimationID.VANGUARD_ATTACK_RANGED)
				.proj(SpotanimID.RAIDS_VANGUARD_RANGE_0)
				.tiles(new int[]{0, 0}, new int[]{-2, 1}, new int[]{2, -1})
				.release(2),
			attack("Magic", Prayer.MAGIC, "The magic one (no tentacles) casts three blasts: one at you, two nearby.",
				"Pray Magic and attack it with Ranged.")
				.npc(NpcID.RAIDS_VANGUARD_MAGIC, AnimationID.VANGUARD_IDLE_MAGIC)
				.anim(AnimationID.VANGUARD_ATTACK_MAGIC)
				.proj(SpotanimID.RAIDS_VANGUARD_MAGIC)
				.tiles(new int[]{0, 0}, new int[]{2, 1}, new int[]{-2, -1})
				.release(2),
			attack("Shuffle", Prayer.NONE, "Every so often they go into their shells and move round the room, hurting anyone in the way.",
				"Step out of their path and wait for them to come back up.")
				.npc(NpcID.RAIDS_VANGUARD_WALKING, AnimationID.VANGUARD_IDLE_BASIC)
				.anim(AnimationID.VANGUARD_WALK),
			attack("Heal", Prayer.NONE, "If one's health gets too far ahead of the others, all three shuffle and heal to full.",
				"Spread damage so all three stay at about the same health.")
				.npc(NpcID.RAIDS_VANGUARD_WALKING, AnimationID.VANGUARD_IDLE_BASIC)
				.anim(AnimationID.VANGUARD_HEAL));
	}

	static Boss vespula()
	{
		return new Boss("Vespula", NpcID.RAIDS_VESPULA_FLYING, AnimationID.VESPULA_FLYING,
			// RAIDS_VESPULA_POISON picked from its name as her sting projectile; not sure.
			attack("Sting", Prayer.RANGED, "She fires her stinger at you, which can poison you badly.",
				"Pray Missiles and keep antipoison handy.")
				.anim(AnimationID.VESPULA_ATTACK_RANGED_FLYING)
				.proj(SpotanimID.RAIDS_VESPULA_POISON)
				.release(2),
			attack("Stung grub", Prayer.NONE, "She stings the lux grubs; a stung grub's meter drains, and at zero it hatches.",
				"Feed stung grubs medivaemia blossoms to fill their meters.")
				.npc(NpcID.RAIDS_VESPULA_CATERPILLAR_INFECTED, AnimationID.LUXGRUB_IDLE_INFECTED),
			// Picked from the names; not sure VESPINE_HATCH is played on the flying soldier.
			attack("Soldier", Prayer.NONE, "A hatched grub becomes a vespine soldier, which heals Vespula and the portal while alive.",
				"Kill it with melee once it drops to the ground.")
				.npc(NpcID.RAIDS_VESPULA_VESPINE_FLYING, AnimationID.VESPULA_FLYING)
				.anim(AnimationID.VESPINE_HATCH),
			attack("Soldier blast", Prayer.NONE, "A grounded soldier that isn't killed in time explodes, hurting anyone nearby.",
				"Kill it quickly, or step away from it.")
				.npc(NpcID.RAIDS_VESPULA_VESPINE_WALKING, AnimationID.VESPINE_WALK)
				.anim(AnimationID.VESPINE_EXPLODE)
				.impact(SpotanimID.RAIDS_VESPULA_VESPINE_EXPLODE),
			// The portal NPC shares its model with the meat tree NPC; check in game that it draws.
			attack("Portal drain", Prayer.NONE, "The portal shoots anyone within 7 tiles, draining 3 Prayer a hit.",
				"Attack it from more than 7 tiles away (long range).")
				.npc(NpcID.RAIDS_VESPULA_PORTAL, AnimationID.RAIDS_VESPULAR_PORTAL_ACTIVE)
				.proj(SpotanimID.RAIDS_VESPULA_PORTAL_ATTACK),
			attack("Enraged", Prayer.NONE, "Attacking the portal while she flies makes her jab hard at anyone next to her.",
				"Wait for her to land before hitting the portal, or stay 2 tiles away.")
				.npc(NpcID.RAIDS_VESPULA_ENRAGED, AnimationID.VESPULA_ATTACK_MELEE_FLYING)
				.anim(AnimationID.VESPULA_ATTACK_MELEE_FLYING),
			attack("Landed", Prayer.NONE, "Below 20% health she lands for about 20 seconds.",
				"Destroy the portal now; that ends the fight.")
				.npc(NpcID.RAIDS_VESPULA_WALKING, AnimationID.VESPULA_IDLE)
				.anim(AnimationID.VESPULA_LANDING));
	}

	static Boss muttadiles()
	{
		// No projectile found by name for either muttadile's ranged or magic attack yet.
		return new Boss("Muttadiles", NpcID.RAIDS_DOGODILE_JUNIOR, AnimationID.DOHGADYLE_IDLE,
			attack("Small: bite", Prayer.MELEE, "The small one bites you when it's next to you.",
				"Pray Melee when it's in melee range.")
				.anim(AnimationID.DOHGADYLE_BITE),
			// DOHGADYLE_BARK picked from its name as the ranged attack; not sure.
			attack("Small: ranged", Prayer.RANGED, "From a distance the small one attacks with ranged.",
				"Pray Missiles when it's not next to you.")
				.anim(AnimationID.DOHGADYLE_BARK),
			// DOHGADYLE_LAZOR picked from its name as the magic attack; not sure.
			attack("Water magic", Prayer.MAGIC, "While the small one lives, the big one fires magic from the water at random players.",
				"Keep praying against the small one; this magic is the weaker threat.")
				.npc(NpcID.RAIDS_DOGODILE_SUBMERGED, AnimationID.DOHGADYLE_IDLE_WATER)
				.anim(AnimationID.DOHGADYLE_LAZOR),
			attack("Meat tree", Prayer.NONE, "Below half health a muttadile walks to the meat tree and eats to heal.",
				"Chop the tree down, or freeze the muttadile so it can't reach it.")
				.npc(NpcID.RAIDS_DOGODILE_MEAT_TREE, -1),
			attack("Big: emerges", Prayer.NONE, "When the small one dies, the big one climbs out of the water.",
				"Get ready to pray Missiles.")
				.npc(NpcID.RAIDS_DOGODILE, AnimationID.DOHGADYLE_IDLE)
				.anim(AnimationID.DOHGADYLE_EMERGE),
			attack("Big: bite", Prayer.MELEE, "The big one bites when you're next to it.",
				"Stay out of its melee range.")
				.npc(NpcID.RAIDS_DOGODILE, AnimationID.DOHGADYLE_IDLE)
				.anim(AnimationID.DOHGADYLE_BITE),
			attack("Big: ranged", Prayer.RANGED, "From a distance the big one attacks with ranged, at least three times before switching.",
				"Keep Protect from Missiles on; its ranged hits hardest.")
				.npc(NpcID.RAIDS_DOGODILE, AnimationID.DOHGADYLE_IDLE)
				.anim(AnimationID.DOHGADYLE_BARK),
			attack("Big: magic", Prayer.RANGED, "Sometimes it switches to magic, at least three times in a row.",
				"Keep Missiles on; its ranged hits much harder than this.")
				.npc(NpcID.RAIDS_DOGODILE, AnimationID.DOHGADYLE_IDLE)
				.anim(AnimationID.DOHGADYLE_LAZOR),
			attack("Big: stomp", Prayer.NONE, "It raises its front legs and slams down, hitting everyone next to it very hard.",
				"Never stand next to the big one.")
				.npc(NpcID.RAIDS_DOGODILE, AnimationID.DOHGADYLE_IDLE)
				.anim(AnimationID.DOHGADYLE_SLAM));
	}

	static Boss guardians()
	{
		// The idle is the guardians' readyanim in the NPC config.
		return new Boss("Guardians", NpcID.RAIDS_STONEGUARDIANS_LEFT, AnimationID.HUMAN_STAFFREADY_STATUE,
			// The coxhelper plugin times guardian attacks off animation 430 (HUMAN_SPEAR_BLOCK).
			attack("Slash", Prayer.MELEE, "A cleaving slash at anyone next to it.",
				"Hit it with a pickaxe, then step two tiles away.")
				.anim(AnimationID.HUMAN_SPEAR_BLOCK),
			// ROCKFALL is a general falling-rock effect, picked from its name; not sure it's the one used here.
			attack("Stomp", Prayer.NONE, "It stomps and a rock falls on the tiles around where you stood.",
				"Step two tiles away right after you attack.")
				// No stomp animation found yet.
				.impact(SpotanimID.ROCKFALL)
				.release(2),
			attack("Push back", Prayer.NONE, "Trying to walk past them gets you knocked back and hurt.",
				"Break both statues with pickaxes before going through.")
				// No push animation found yet.
				.npc(NpcID.RAIDS_STONEGUARDIANS_RIGHT, AnimationID.HUMAN_STAFFREADY_STATUE));
	}

	static Boss shamans()
	{
		// The CoX shamans seem to share the Shayzien lizardman animations; picked by name, not sure.
		return new Boss("Lizardman shamans", NpcID.RAIDS_LIZARDSHAMAN_A, AnimationID.SHAY_LIZARD_WARRIOR_READY,
			attack("Melee", Prayer.RANGED, "A melee hit, even from a diagonal tile.",
				"Pray Missiles and stay back so it can't melee you.")
				.anim(AnimationID.SHAY_LIZARD_WARRIOR_ATTACK_MELEE),
			// LIZARDMAN_SPIT is the ordinary lizardmen's projectile, picked from its name; not sure.
			attack("Ranged", Prayer.RANGED, "Its normal attack from a distance.",
				"Pray Missiles.")
				.anim(AnimationID.SHAY_LIZARD_WARRIOR_ATTACK_RANGED)
				.proj(SpotanimID.LIZARDMAN_SPIT)
				.release(2),
			attack("Acid spit", Prayer.NONE, "A green blob lands on your tile, hits through prayer and poisons you.",
				"Step off your tile as soon as you see it.")
				.anim(AnimationID.SHAY_LIZARD_WARRIOR_ATTACK_RANGED)
				.proj(SpotanimID.LIZARDSHAMAN_SPIT_ACID)
				.impact(SpotanimID.LIZARDSHAMAN_ACID_SPLASH)
				.release(2),
			attack("Jump", Prayer.NONE, "It leaps into the air and crashes down where you stood.",
				"Move a couple of tiles as soon as it jumps.")
				.anim(AnimationID.SHAYZIEN_LIZARD_BOSS_JUMP),
			attack("Spawns", Prayer.NONE, "The ground shakes and three small purple spawns appear next to you.",
				"Run away from them before they explode.")
				.anim(AnimationID.SHAYZIEN_LIZARD_BOSS_MINION_SUMMON),
			// The spawn NPC is the surface shamans' one; the raid uses the same spawns.
			attack("Spawn blast", Prayer.NONE, "A few seconds later the spawns explode, hurting anyone within 2 tiles.",
				"Be at least 3 tiles away when they go off.")
				.npc(NpcID.ZEAH_LIZARDSHAMAN_SPAWN, AnimationID.SHAY_LIZARD_WARRIOR_READY)
				.impact(SpotanimID.LIZARDSHAMAN_SPAWN_EXPLODE)
				.release(3));
	}

	static Boss iceDemon()
	{
		// The idle is the demon readyanim from the NPC config.
		return new Boss("Ice demon", NpcID.RAIDS_ICEDEMON_COMBAT, AnimationID.DEMON_READY,
			attack("Ice storm", Prayer.NONE, "It waits inside an ice storm that blocks the way on.",
				"Light the four braziers with kindling from the trees outside.")
				.npc(NpcID.RAIDS_ICEDEMON_NONCOMBAT, AnimationID.DEMON_READY),
			attack("Snow boulder", Prayer.RANGED, "A slow snowball that hits around you; used when you pray Missiles.",
				"Pray Missiles so it only uses this, and step aside.")
				// Guess from the demon skeleton; check in game.
				.anim(AnimationID.DEMON_ATTACK)
				.proj(SpotanimID.RAIDS_ICEDEMON_ICEBALL_TRAVEL)
				.impact(SpotanimID.RAIDS_ICEDEMON_ICEBALL_HIT)
				.release(2),
			// ICE_BURST_TRAVEL and ICE_BURST_IMPACT are the normal Ice Burst spell, picked from the names.
			attack("Ice Burst", Prayer.RANGED, "A fast, hard-to-see ice spell it uses when you pray Magic.",
				"Pray Missiles instead, so it throws the slower boulder.")
				// Guess from the demon skeleton; check in game.
				.anim(AnimationID.DEMON_CASTING)
				.proj(SpotanimID.ICE_BURST_TRAVEL)
				.impact(SpotanimID.ICE_BURST_IMPACT)
				.release(2));
	}

	static Boss mystics()
	{
		// The idle is the mystics' readyanim in the NPC config. The spell graphics are the normal
		// spells', picked by name.
		return new Boss("Skeletal mystics", NpcID.RAIDS_SKELETONMYSTIC_A, AnimationID.SKELETON_UPDATE_READY,
			attack("Fire Blast", Prayer.MAGIC, "Their usual magic attack, from up to 10 tiles away.",
				"Pray Magic and kill them one at a time with Ranged.")
				// Guess from the skeleton animations' names; check in game.
				.anim(AnimationID.SKELETON_UPDATE_MAGE_CASTING)
				.proj(SpotanimID.FIREBLAST_TRAVEL)
				.impact(SpotanimID.FIREBLAST_IMPACT)
				.release(2),
			attack("Vulnerability", Prayer.MAGIC, "A curse that hurts you and lowers your Defence.",
				"Pray Magic.")
				// Guess from the skeleton animations' names; check in game.
				.anim(AnimationID.SKELETON_UPDATE_MAGE_CASTING)
				.proj(SpotanimID.VULNERABILITY_TRAVEL)
				.impact(SpotanimID.VULNERABILITY_IMPACT)
				.release(2),
			attack("Punch", Prayer.MELEE, "If you pray Magic and it can reach you, it walks up and punches you.",
				"Stand where it can't reach you, such as behind a corner.")
				// Guess from the skeleton animations' names; check in game.
				.anim(AnimationID.SKELETON_UPDATE_ATTACK_WEAPON));
	}

	static Boss deathlyRanger()
	{
		// The idle is the rangers' readyanim in the NPC config. No projectile found by name yet.
		return new Boss("Deathly rangers", NpcID.RAIDS_TIGHTROPE_RANGER, AnimationID.HUMAN_READY,
			attack("Shot", Prayer.RANGED, "They shoot anyone who crosses the tightrope, all landing at once.",
				"Pray Missiles; it only lowers the damage, so cross at full health.")
				// Guess: the normal human bow animation; check in game.
				.anim(AnimationID.HUMAN_BOW));
	}

	static Boss deathlyMage()
	{
		// The idle is the mages' readyanim in the NPC config. No projectile found by name yet.
		return new Boss("Deathly mages", NpcID.RAIDS_TIGHTROPE_MAGE, AnimationID.HUMAN_STAFFREADY,
			attack("Spell", Prayer.MAGIC, "They cast at anyone who crosses the tightrope, all landing at once.",
				"Pray Magic; kill the mages first if you fight them.")
				// Guess: the normal human staff cast animation; check in game.
				.anim(AnimationID.HUMAN_CASTSTRIKE_STAFF));
	}

	static Boss olm()
	{
		return new Boss("Great Olm", NpcID.OLM_HEAD, AnimationID.OLM_HEAD_IDLE_FRONT,
			attack("Magic orb", Prayer.MAGIC, "Olm's standard magic attack.",
				"Pray Magic when his attacks switch to magic.").olm(Demo.MAGIC_ORB),
			attack("Range crystal", Prayer.RANGED, "Olm's standard ranged attack.",
				"Pray Missiles when his attacks switch to ranged.").olm(Demo.RANGED_CRYSTAL),
			attack("Magic sphere", Prayer.MAGIC, "A purple sphere: hits hard and halves your prayer unless you pray against it.",
				"Pray Magic before it lands.").olm(Demo.MAGIC_SPHERE),
			attack("Range sphere", Prayer.RANGED, "A green sphere: hits hard and halves your prayer unless you pray against it.",
				"Pray Missiles before it lands.").olm(Demo.RANGED_SPHERE),
			attack("Melee sphere", Prayer.MELEE, "A red sphere: hits hard and halves your prayer unless you pray against it.",
				"Pray Melee before it lands.").olm(Demo.MELEE_SPHERE),
			attack("Fire wall", Prayer.NONE, "Two walls of fire land either side of you; anyone still between them is burned.",
				"Walk out of the gap quickly, or douse the fire with a water spell.").olm(Demo.FIRE_WALL),
			attack("Acid spray", Prayer.NONE, "Acid pools land around the room and poison anyone standing in them.",
				"Don't stand on the pools.").olm(Demo.ACID_SPRAY),
			attack("Acid drip", Prayer.NONE, "You drip acid for a while, leaving pools behind you.",
				"Keep moving, away from your team.").olm(Demo.ACID_DRIP),
			attack("Burn with me", Prayer.NONE, "Burns you and spreads to anyone standing next to you.",
				"Move away from your team until it wears off.").olm(Demo.BURN_WITH_ME),
			attack("Crystal bomb", Prayer.NONE, "A crystal lands, then explodes a few seconds later.",
				"Get a few tiles away from it.").olm(Demo.CRYSTAL_BOMB),
			attack("Roof crystals", Prayer.NONE, "Crystals fall from the roof around you.",
				"Keep moving off the tiles they fall on.").olm(Demo.FALLING_CRYSTALS),
			attack("Life siphon", Prayer.NONE, "Two pools appear; anyone not on one when it ends is hurt and Olm heals.",
				"Stand on a pool until it ends.").olm(Demo.LIFE_SIPHON),
			attack("Clench", Prayer.NONE, "One big hit on the melee hand makes it clench and stop taking damage for a while.",
				"Kill the mage hand first, then the melee hand can't clench.").olm(Demo.HAND_CRIPPLED),
			attack("Crystal burst", Prayer.NONE, "Crystal symbol: crystals burst out under the players.",
				"Move off your tile as soon as you see it.").olm(Demo.HAND_CRYSTALS),
			attack("Lightning", Prayer.NONE, "Lightning symbol: bolts cross the floor and turn off your prayers.",
				"Step out of the bolts' lines.").olm(Demo.HAND_LIGHTNING),
			attack("Swap", Prayer.NONE, "Swirl symbol: you swap places with your paired teammate.",
				"Stand on the same tile as your partner.").olm(Demo.HAND_PORTALS),
			attack("Heal hand", Prayer.NONE, "Infinity symbol: damage to the hand heals it instead.",
				"Stop attacking the hand until the symbol goes.").olm(Demo.HAND_HEAL));
	}
}
