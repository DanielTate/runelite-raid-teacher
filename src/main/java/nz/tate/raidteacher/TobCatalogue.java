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

/** Theatre of Blood. */
final class TobCatalogue
{
	private TobCatalogue()
	{
	}

	static Raid raid()
	{
		return new Raid("Theatre of Blood", "ToB",
			maiden(),
			bloat(),
			nylocasWaves(),
			nylocasVasilias(),
			sotetseg(),
			xarpus(),
			verzikPhase1(),
			verzikPhase2(),
			verzikPhase3());
	}

	static Boss maiden()
	{
		return new Boss("Maiden", NpcID.TOB_MAIDEN_100, AnimationID.MAIDEN_IDLE,
			// Which of her two attack animations is the magic attack and which the blood throw is
			// picked from the names only.
			attack("Blackstorm", Prayer.MAGIC, "Her normal magic attack, aimed at the closest player; it can lower your stats.",
				"Pray Magic if you're the one closest to her.")
				.anim(AnimationID.MAIDEN_ATTACK_SPECIAL)
				.proj(SpotanimID.MAIDEN_SHADOW_PROJ)
				.release(2),
			attack("Blood throw", Prayer.NONE, "She throws blood at every player; standing in it hurts you and heals her.",
				"Step off your tile as soon as she throws, and don't walk through the blood.")
				.anim(AnimationID.MAIDEN_ATTACK_BLOOD)
				.proj(SpotanimID.MAIDEN_BLOOD_PROJ)
				.impact(SpotanimID.MAIDEN_LINGERING_BLOOD)
				.release(2)
				.tiles(new int[]{0, 0}, new int[]{2, 1}, new int[]{-1, -2}),
			attack("Healers", Prayer.NONE, "At 70%, 50% and 30% health red nylocas crawl in and heal her if they reach her.",
				"Freeze them with Ice Barrage and kill them before they reach her.")
				// The Matomenos's idle and walk are from its NPC config.
				.npc(NpcID.MAIDEN_ELEMENTAL, AnimationID.ELEMENTAL_IDLE)
				.anim(AnimationID.ELEMENTAL_WALK),
			attack("Blood spawn", Prayer.NONE, "Some blood splats turn into a blood spawn that wanders around leaving a trail of blood.",
				"Don't walk on its trail; freeze or kill it if it gets in the way.")
				// Picked from the NPC name (MAIDEN_BLOOD_SLUG).
				.npc(NpcID.MAIDEN_BLOOD_SLUG, AnimationID.TOB_BLOOD_SPAWN_WALK)
				.anim(AnimationID.TOB_BLOOD_SPAWN_WALK),
			attack("New form", Prayer.NONE, "Her look changes at 70%, 50% and 30% health, each time a new group of nylocas spawns.",
				"Get ready to freeze the next group.")
				.npc(NpcID.TOB_MAIDEN_30, AnimationID.MAIDEN_IDLE)
				.anim(AnimationID.MAIDEN_IDLE));
	}

	static Boss bloat()
	{
		return new Boss("Pestilent Bloat", NpcID.TOB_BLOAT, AnimationID.TOB_BLOAT_WALK,
			attack("Flies", Prayer.RANGED, "While it walks, its flies keep hitting anyone it can see and spread between players.",
				"Hide behind the middle pillar; Protect from Missiles only lowers the damage.")
				.anim(AnimationID.TOB_BLOAT_WALK)
				.impact(SpotanimID.TOB_BLOAT_FLIES_SMALL),
			attack("Falling flesh", Prayer.NONE, "Below 90% health, hands fall from the ceiling while it walks and stun anyone they hit.",
				"Watch for their shadows on the floor and step off them.")
				// The hand falls onto the viewer's tile; the warning shadows can't be drawn.
				.anim(AnimationID.TOB_BLOAT_WALK)
				.impact(SpotanimID.TOB_BLOAT_FALLING_FLESH1),
			attack("Shuts down", Prayer.NONE, "Every so often it stops and slumps down; now it takes full damage.",
				"Run in and hit it as hard as you can.")
				.npc(NpcID.TOB_BLOAT, -1)
				.anim(AnimationID.TOB_BLOAT_SLEEP),
			attack("Stomp", Prayer.NONE, "Just before it gets up it stomps, hitting everyone nearby hard and undoing any Defence drain.",
				"Eat up before it wakes, or step away from it.")
				// No stomp animation found in the game values, so only the model is shown.
				.npc(NpcID.TOB_BLOAT, AnimationID.TOB_BLOAT_WALK));
	}

	static Boss nylocasWaves()
	{
		return new Boss("Nylocas waves", NpcID.TOB_NYLOCAS_FIGHTING_MELEE, AnimationID.TOP_SPIDER_MELEE_IDLE,
			attack("Grey nylocas", Prayer.MELEE, "Grey nylocas can only be hurt by melee; they attack the pillars or you.",
				"Use melee only; one hit with the wrong style and you can't hurt it.")
				.anim(AnimationID.TOP_SPIDER_MELEE_ATTACK),
			attack("Green nylocas", Prayer.RANGED, "Green nylocas can only be hurt by ranged and spit spines at you.",
				"Use ranged only; one hit with the wrong style and you can't hurt it.")
				.npc(NpcID.TOB_NYLOCAS_FIGHTING_RANGED, AnimationID.TOP_SPIDER_RANGED_IDLE)
				.anim(AnimationID.TOP_SPIDER_RANGED_ATTACK)
				.proj(SpotanimID.TOB_NYLOCAS_RANGEDPROJECTILE_SIZE1),
			attack("Blue nylocas", Prayer.MAGIC, "Blue nylocas can only be hurt by magic and cast at you.",
				"Use magic only; one hit with the wrong style and you can't hurt it.")
				// No magic nylocas projectile found in the game values.
				.npc(NpcID.TOB_NYLOCAS_FIGHTING_MAGIC, AnimationID.TOP_SPIDER_MAGIC_IDLE)
				.anim(AnimationID.TOP_SPIDER_MAGIC_ATTACK),
			attack("Big nylocas", Prayer.MELEE, "Big ones hit harder and split into two small ones when they die.",
				"Kill them early, and be ready for the two that come out.")
				.npc(NpcID.TOB_NYLOCAS_BIG_FIGHTING_MELEE, AnimationID.TOP_SPIDER_MELEE_IDLE)
				.anim(AnimationID.TOP_SPIDER_MELEE_ATTACK),
			attack("Explode", Prayer.NONE, "A nylocas left alive for 30 seconds explodes, hurting anyone next to it.",
				"Kill new ones quickly, and don't stand next to old ones.")
				.anim(AnimationID.TOP_SPIDER_MELEE_DEATH_DETONATE)
				.impact(SpotanimID.TOB_NYLOCAS_DEATH_MELEE_DETONATE));
		// No "pillar falls" button: the pillar is scenery and its NPC is an invisible click-box,
		// so there is nothing to show.
	}

	static Boss nylocasVasilias()
	{
		// Vasilias's animations are the small nylocas ones, picked from the names only.
		return new Boss("Nylocas Vasilias", NpcID.NYLOCAS_BOSS_MELEE, AnimationID.TOP_SPIDER_MELEE_IDLE,
			attack("Drops in", Prayer.NONE, "After the last wave, the big nylocas drops from the ceiling into the middle of the room.",
				"Heal up and boost while it lands.")
				.npc(NpcID.NYLOCAS_BOSS_SPAWNING, AnimationID.TOP_SPIDER_MELEE_IDLE)
				.anim(AnimationID.TOP_SPIDER_MELEE_SPAWN),
			attack("Grey form", Prayer.MELEE, "In grey it attacks with melee and can only be hurt by melee.",
				"Pray Melee and hit it with melee.")
				.anim(AnimationID.TOP_SPIDER_MELEE_ATTACK),
			attack("Green form", Prayer.RANGED, "In green it fires spines and can only be hurt by ranged.",
				"Pray Missiles and hit it with ranged.")
				.npc(NpcID.NYLOCAS_BOSS_RANGED, AnimationID.TOP_SPIDER_RANGED_IDLE)
				.anim(AnimationID.TOP_SPIDER_RANGED_ATTACK)
				.proj(SpotanimID.TOB_NYLOCAS_RANGEDPROJECTILE_SIZE2),
			attack("Blue form", Prayer.MAGIC, "In blue it casts magic and can only be hurt by magic.",
				"Pray Magic and hit it with magic.")
				// No magic projectile found in the game values.
				.npc(NpcID.NYLOCAS_BOSS_MAGIC, AnimationID.TOP_SPIDER_MAGIC_IDLE)
				.anim(AnimationID.TOP_SPIDER_MAGIC_ATTACK),
			attack("Wrong style", Prayer.NONE, "It changes colour every 6 seconds; hitting it with the wrong style hurts you and heals it.",
				"Watch its colour and switch gear and prayer every time it changes.")
				.npc(NpcID.NYLOCAS_BOSS_MAGIC, AnimationID.TOP_SPIDER_MAGIC_IDLE)
				.anim(AnimationID.TOP_SPIDER_MAGIC_IDLE));
	}

	static Boss sotetseg()
	{
		return new Boss("Sotetseg", NpcID.TOB_SOTETSEG_COMBAT, AnimationID.TOB_SOTETSEG_IDLE,
			attack("Red orb", Prayer.MAGIC, "A small red orb; if it hits you, your protection prayers are turned off for a moment.",
				"Pray Magic for red orbs.")
				.anim(AnimationID.TOB_SOTETSEG_ATTACK_RANGED)
				.proj(SpotanimID.TOB_SOTETSEG_MAGING)
				.release(2),
			attack("Black orb", Prayer.RANGED, "Orbs bounce off one player to the next as red or black ones.",
				"Pray Missiles for black orbs, and keep switching as they come.")
				// In the game these bounce from a teammate; here they come from Sotetseg.
				.anim(AnimationID.TOB_SOTETSEG_ATTACK_RANGED)
				.proj(SpotanimID.TOB_SOTETSEG_RANGING)
				.release(2),
			attack("Melee", Prayer.MELEE, "A lunge with its horns at anyone next to it.",
				"Pray Melee if you're standing next to it.")
				.anim(AnimationID.TOB_SOTETSEG_ATTACK_MELEE),
			attack("Big red ball", Prayer.NONE, "After 10 orbs it fires a slow, huge ball that can kill one player on their own.",
				"Have teammates stand next to you so the damage is split between you.")
				.anim(AnimationID.TOB_SOTETSEG_ATTACK_RANGED)
				.proj(SpotanimID.TOB_SOTETSEG_SHAREDATTACK)
				.impact(SpotanimID.TOB_SOTETSEG_SHAREDATTACK_IMPACT)
				.release(2),
			attack("Wrong tile", Prayer.NONE, "In the maze, stepping on a wrong tile blasts everyone near it.",
				"Follow the runner's glowing red tiles exactly.")
				// The blast spot animation is picked from its name (TOB_SOTETSEG_ZAP); the maze can't be drawn.
				.impact(SpotanimID.TOB_SOTETSEG_ZAP),
			attack("Maze: tornado", Prayer.NONE, "Once the runner reaches the fourth row, a red tornado chases the team along the path.",
				"Keep ahead of it and don't let it catch you.")
				// The tornado NPC and its idle are from its NPC config.
				.npc(NpcID.TOB_SOTETSEG_CREEPER, AnimationID.TOB_SHADOW_PROJECTILE));
	}

	static Boss xarpus()
	{
		return new Boss("Xarpus", NpcID.TOB_XARPUS_COMBAT, AnimationID.TOB_XARPUS_IDLE,
			attack("Exhumed", Prayer.NONE, "At the start, skeletons rise from the floor and Xarpus absorbs their energy to heal.",
				"Stand on each one as it appears to stop it healing him.")
				// The energy flies from the skeleton to Xarpus, so only his absorb animation is shown.
				.npc(NpcID.TOB_XARPUS_FEEDING, AnimationID.TOB_XARPUS_IDLE)
				.anim(AnimationID.TOB_XARPUS_ABSORB),
			attack("Poison spit", Prayer.NONE, "He spits poison at a player; the splash hits nearby tiles and stays on the floor all fight.",
				"Step off your tile when he spits, and never walk on the poison.")
				.anim(AnimationID.TOB_XARPUS_ATTACK_RANGED)
				.proj(SpotanimID.TOB_XARPUS_ACIDSPIT)
				.impact(SpotanimID.TOB_XARPUS_ACIDSPLASH)
				.release(2),
			attack("Under him", Prayer.NONE, "Anyone standing under him gets hit over and over.",
				"Don't stand under him.")
				.impact(SpotanimID.TOB_XARPUS_GUANO),
			attack("Stare", Prayer.NONE, "Below 25% he stares at one corner; hitting him from there hurts a lot.",
				"Only attack from a corner he isn't looking at.")
				// No screech or stare animation found; this shows the hit back.
				.anim(AnimationID.TOB_XARPUS_ATTACK_RANGED)
				.proj(SpotanimID.TOB_XARPUS_ACIDSPIT)
				.impact(SpotanimID.TOB_XARPUS_ACIDSPLASH)
				.release(2));
	}

	static Boss verzikPhase1()
	{
		return new Boss("Verzik Vitur (phase 1)", NpcID.VERZIK_PHASE1, AnimationID.VERZIK_PHASE1_IDLE,
			attack("Blast", Prayer.MAGIC, "She charges a huge magic blast at everyone not hidden behind a pillar.",
				"Hide behind a pillar before it fires, and pray Magic.")
				.anim(AnimationID.VERZIK_PHASE1_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE1_PROJECTILE)
				.impact(SpotanimID.VERZIK_PHASE1_IMPACT)
				.release(2),
			attack("Pillar falls", Prayer.NONE, "Each blast damages the pillar; when it breaks it falls and hurts anyone next to it.",
				"Move to the next pillar before yours breaks.")
				// The pillar NPC is picked from its name (VERZIK_COLLAPSING_PILLAR_NPC).
				.npc(NpcID.VERZIK_COLLAPSING_PILLAR_NPC, -1)
				.anim(AnimationID.VERZIK_PILLAR_COLLAPSE),
			attack("Dawnbringer", Prayer.NONE, "Her shield stops most damage; only the Dawnbringer's special attack really hurts her.",
				"Take turns using the Dawnbringer special, then drop it for the next player.")
				.anim(AnimationID.VERZIK_PHASE1_DEFEND));
	}

	static Boss verzikPhase2()
	{
		// Phase 2's ranged and magic attacks all use her one "attack magic" animation here; which
		// animation each really uses is picked from the names only.
		return new Boss("Verzik Vitur (phase 2)", NpcID.VERZIK_PHASE2, AnimationID.VERZIK_PHASE2_IDLE,
			attack("Urn bomb", Prayer.RANGED, "She throws a bomb at every player's tile.",
				"Step off your tile before it lands; Protect from Missiles halves it.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE2_RANGED)
				.impact(SpotanimID.VERZIK_RANGED_IMPACT)
				.release(2),
			attack("Body slam", Prayer.NONE, "If you're next to her she may slam you instead, knocking you back and stunning you.",
				"Step back from her before she attacks; prayer doesn't help.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MELEE),
			attack("Under her", Prayer.NONE, "Standing under her gets you stomped hard and thrown out.",
				"Never stand under her.")
				// No stomp animation found, so only the model is shown.
				.npc(NpcID.VERZIK_PHASE2, AnimationID.VERZIK_PHASE2_IDLE),
			attack("Lightning", Prayer.NONE, "A lightning ball bounces between players and hits hard if you're far from the team.",
				"Keep your spot so it passes through Verzik and hurts her.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE2_LIGHTNING)
				.release(2),
			attack("Nylocas", Prayer.NONE, "She sends out small nylocas that chase a player and explode.",
				"Let them get close, then run away so they explode on nobody.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE2_SPAWNING)
				.release(2)
				.tiles(new int[]{-3, 1}, new int[]{3, 1}, new int[]{0, -2}),
			attack("Explode", Prayer.NONE, "A chasing nylocas explodes when it reaches you, or after a while on its own.",
				"Don't drag them into your team.")
				.npc(NpcID.VERZIK_NYLOCAS_MELEE, AnimationID.TOP_SPIDER_MELEE_WALK)
				.anim(AnimationID.TOP_SPIDER_MELEE_DEATH_DETONATE)
				.impact(SpotanimID.TOB_NYLOCAS_DEATH_MELEE_DETONATE),
			attack("Purple ball", Prayer.NONE, "A slow purple ball hits hard where it lands and becomes a purple crab.",
				"Move off the tile it's aimed at.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE2_SPAWN_ARMOUREDTANK_PROJ)
				.release(2),
			attack("Purple crab", Prayer.NONE, "The purple crab heals Verzik until it's killed; only poison or venom hurts it.",
				"Hit it once with a poisoned or venom weapon to kill it and hurt her.")
				// Picked from the NPC name (TOB_VERZIK_PHASE2_ARMOUREDNYLOCAS) and the "spider tank" animations.
				.npc(NpcID.TOB_VERZIK_PHASE2_ARMOUREDNYLOCAS, AnimationID.TOB_SPIDER_TANK_IDLE)
				.anim(AnimationID.TOB_SPIDER_TANK_SPAWN),
			attack("Red nylocas", Prayer.NONE, "Below 35% she summons two red nylocas to heal her; hitting her then heals her too.",
				"Kill the red nylocas first and don't hit her while she summons.")
				.anim(AnimationID.VERZIK_PHASE2_HEAL),
			attack("Blood magic", Prayer.MAGIC, "Below 35% she casts blood magic that hits everyone near its target and heals her.",
				"Pray Magic and spread out.")
				.anim(AnimationID.VERZIK_PHASE2_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE2_BLOODPROJ)
				.impact(SpotanimID.VERZIK_PHASE2_BLOODIMPACT)
				.release(2));
	}

	static Boss verzikPhase3()
	{
		return new Boss("Verzik Vitur (phase 3)", NpcID.VERZIK_PHASE3, AnimationID.VERZIK_PHASE3_IDLE,
			attack("Melee", Prayer.NONE, "A heavy hit on everyone next to her that prayer can't stop.",
				"The player she's attacking steps under or away just before she hits.")
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_MELEE),
			attack("Ranged", Prayer.RANGED, "She stomps and fires barbs at every player.",
				"Pray Missiles when she stomps.")
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_RANGED)
				.proj(SpotanimID.VERZIK_PHASE3_RANGEPROJ)
				.release(2),
			attack("Magic", Prayer.MAGIC, "She crackles with blue energy and fires a blue orb at every player.",
				"Pray Magic when she glows blue.")
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_MAGIC)
				.proj(SpotanimID.VERZIK_PHASE3_MAGEPROJ)
				.release(2),
			attack("Nylocas", Prayer.NONE, "Her first special: small nylocas that chase a player and explode.",
				"Run them away from the team, or freeze them.")
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_SUMMON)
				.proj(SpotanimID.VERZIK_PHASE2_SPAWNING)
				.release(2)
				.tiles(new int[]{-3, 1}, new int[]{3, 1}, new int[]{0, -2}),
			attack("Webs", Prayer.NONE, "She moves to the middle and throws webs; a web traps you and hurts a lot if no one frees you.",
				"Keep moving; attack the web to free a trapped teammate.")
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_WEBSPIN)
				.proj(SpotanimID.VERZIK_P3_WEB_PROJ)
				.release(2)
				.tiles(new int[]{0, 0}, new int[]{-2, 1}, new int[]{2, -1}),
			attack("Yellows", Prayer.NONE, "She charges a big blast and yellow pools appear; anyone not on a pool is hit hard.",
				"Stand on your own pool, one player per pool.")
				// The yellow pools can't be drawn; the impact is the shield you get on a pool.
				.anim(AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST)
				.proj(SpotanimID.VERZIK_POWERBLAST_PROJANIM_DOWN)
				.impact(SpotanimID.VERZIK_POWERBLAST_PROTECTION)
				.release(3),
			attack("Green ball", Prayer.NONE, "A green ball that takes most of your health unless you pass it on by standing next to a teammate.",
				"Heal up and take it, or stand next to a teammate who hasn't had it yet.")
				// No animation found for this attack, so only the ball is shown.
				.proj(SpotanimID.VERZIK_ACIDBOMB_PROJANIM)
				.impact(SpotanimID.VERZIK_ACIDBOMB_IMPACT),
			attack("Tornadoes", Prayer.NONE, "Below 20% a purple tornado chases each player; a hit takes half your health and heals her.",
				"Keep moving so yours never catches you.")
				// The tornado NPC and its idle are from its NPC config; the spot animation is picked
				// from its name (VERZIK_P3_CREEPER_SPOT).
				.npc(NpcID.TOB_VERZIK_CREEPER, AnimationID.TOB_SHADOW_PROJECTILE)
				.impact(SpotanimID.VERZIK_P3_CREEPER_SPOT));
	}
}
