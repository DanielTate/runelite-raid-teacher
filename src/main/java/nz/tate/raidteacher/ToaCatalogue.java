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
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prayer;
import nz.tate.raidteacher.Catalogue.Raid;

/** Tombs of Amascut. */
final class ToaCatalogue
{
	// Tiles behind the viewer, for attacks that land in a line or a spread.
	private static final int[][] SPREAD = {{-2, 1}, {2, 1}, {0, -2}, {-3, -2}, {3, -2}};

	private ToaCatalogue()
	{
	}

	static Raid raid()
	{
		return new Raid("Tombs of Amascut", "ToA",
			kephri(),
			kephriScarabs(),
			akkha(),
			akkhaShadow(),
			zebak(),
			baboons(),
			baba(),
			wardensPhase1(),
			elidinisWarden(),
			tumekensWarden(),
			obeliskPhase2(),
			wardensPhase3());
	}

	static Boss kephri()
	{
		return new Boss("Kephri", NpcID.TOA_KEPHRI_BOSS_SHIELDED, AnimationID.NPC_KEPHRI_IDLE,
			attack("Fireball", Prayer.MAGIC, "She lobs a fireball that lands where the shadow on the floor is.",
				"Step off the shadow before it lands; Protect from Magic only softens it.")
				.anim(AnimationID.NPC_KEPHRI_ATTACK_MAGIC_RADIAL)
				.proj(SpotanimID.VORKATH_AREA_TRAVEL_SMALL)
				.impact(SpotanimID.VFX_SCARAB_EXPLOSION01)
				.release(2),
			// Her special attack animation; the dung falling is shown on the viewer.
			attack("Dung strike", Prayer.NONE, "Scarabs buzz round you, then she knocks you back and drops a line of dung.",
				"When scarabs circle you, move so the dung won't block your team.")
				.anim(AnimationID.NPC_KEPHRI_ATTACK_SPECIAL_EGGS)
				.impact(SpotanimID.KEPHRI_DUNG_DROP)
				.release(2),
			// The "dung ball" projectile uses the dark egg's model, so it is the egg in flight.
			attack("Egg drop", Prayer.NONE, "She lays eggs around the room that explode or hatch agile scarabs.",
				"Smash the eggs quickly, the big dark ones first.")
				.anim(AnimationID.NPC_KEPHRI_ATTACK_SPECIAL_EGGS)
				.proj(SpotanimID.PROJECTILE_DUNGBALL01)
				.tiles(SPREAD)
				.release(2),
			attack("Bombers", Prayer.NONE, "While her shield is down, scarabs fly in and explode like her fireball.",
				"Watch for its shadow on the floor and step off it.")
				.npc(NpcID.TOA_KEPHRI_BOSS_WEAK, AnimationID.NPC_KEPHRI_STUNNED_IDLE)
				.proj(SpotanimID.KEPHRI_KAMIKAZE_SCARAB)
				.impact(SpotanimID.KEPHRI_KAMIKAZE_SCARAB_EXPLODE)
				.release(2),
			attack("Shield down", Prayer.NONE, "When her shield breaks she's dazed and calls her scarabs to rebuild it.",
				"Kill the scarab swarms before they reach her, then the big scarabs.")
				.npc(NpcID.TOA_KEPHRI_BOSS_WEAK, AnimationID.NPC_KEPHRI_STUNNED_IDLE)
				.anim(AnimationID.NPC_KEPHRI_STUNNED),
			attack("Final phase", Prayer.NONE, "After three shields she knocks everyone back and can be hit directly.",
				"Avoid her fireballs and finish her off.")
				.npc(NpcID.TOA_KEPHRI_BOSS_ENRAGE, AnimationID.NPC_KEPHRI_IDLE)
				.anim(AnimationID.NPC_KEPHRI_STUNNED_WAKEUP));
	}

	static Boss kephriScarabs()
	{
		return new Boss("Kephri's scarabs", NpcID.TOA_KEPHRI_SHIELD_SCARAB, AnimationID.NPC_SWARM01_SCARAB01_IDLE01,
			attack("Scarab swarm", Prayer.NONE, "Swarms crawl to Kephri and give her back some shield.",
				"Kill each swarm before it reaches her; any hit kills it.")
				.anim(AnimationID.NPC_SWARM01_SCARAB01_INTEGRATE01),
			attack("Soldier", Prayer.MELEE, "Hits with melee and sends swarms to heal Kephri's shield.",
				"Pray Melee and kill it, or trap it behind dung.")
				.npc(NpcID.TOA_KEPHRI_GUARDIAN_MELEE, AnimationID.NPC_SCARAB_IDLE)
				.anim(AnimationID.NPC_SCARAB_ATTACK)
				.impact(SpotanimID.TOA_KEPHRI_MELEE_HEAL),
			// Unconfirmed: check in game. A ToA plugin names projectile 01 as the agile
			// scarab's, so the spitting scarab is given 02.
			attack("Spitter", Prayer.RANGED, "Spits at everyone nearby and can poison; some damage gets through prayer.",
				"Pray Missiles and kill it early.")
				.npc(NpcID.TOA_KEPHRI_GUARDIAN_RANGED, AnimationID.NPC_SCARAB_IDLE)
				.anim(AnimationID.NPC_SCARAB_RANGED_ATTACK)
				.proj(SpotanimID.TOA_SCARAB_RANGED_PROJECTILE02)
				.impact(SpotanimID.TOA_SCARAB_RANGED_IMPACT02),
			attack("Arcane", Prayer.MAGIC, "Slowly charges a swarm, then blasts it for big damage.",
				"Pray Magic and hit it hard so it moves away before it finishes.")
				.npc(NpcID.TOA_KEPHRI_GUARDIAN_MAGE, AnimationID.NPC_SCARAB_FLYING_ATTACK)
				.anim(AnimationID.NPC_SCARAB_FLYING_ATTACK)
				.impact(SpotanimID.TOA_KEPHRI_MAGE_CHARGE),
			attack("Agile", Prayer.RANGED, "Hatches from a dark egg, shoots you and runs away if you chase it.",
				"Smash dark eggs before they hatch, or kill it with ranged.")
				.npc(NpcID.TOA_KEPHRI_SCARAB_RANGEKITE, AnimationID.NPC_SCARAB_FLYING_IDLE)
				.anim(AnimationID.NPC_SCARAB_FLYING_ATTACK)
				.proj(SpotanimID.TOA_SCARAB_RANGED_PROJECTILE01)
				.impact(SpotanimID.TOA_SCARAB_RANGED_IMPACT01));
	}

	static Boss akkha()
	{
		return new Boss("Akkha", NpcID.AKKHA_MELEE, AnimationID.NPC_AKKHA_IDLE_SPEAR,
			attack("Melee", Prayer.MELEE, "His hardest hit; it can also hit players next to you.",
				"Pray Melee, and don't stand next to the person he's hitting.")
				.anim(AnimationID.NPC_AKKHA_ATTACK_MELEE_SPEAR),
			attack("Ranged", Prayer.RANGED, "A sand blast that hits everyone in the room.",
				"Pray Missiles; he also prays against ranged in this style.")
				.npc(NpcID.AKKHA_RANGE, AnimationID.NPC_AKKHA_IDLE_SPEAR)
				.anim(AnimationID.NPC_AKKHA_ATTACK_RANGED_SPEAR)
				.proj(SpotanimID.AKKHA_RANGED_TRAVEL)
				.release(2),
			attack("Magic", Prayer.MAGIC, "A glowing red sand blast that hits everyone in the room.",
				"Pray Magic; he also prays against magic in this style.")
				.npc(NpcID.AKKHA_MAGE, AnimationID.NPC_AKKHA_IDLE_SPEAR)
				.anim(AnimationID.NPC_AKKHA_ATTACK_MAGIC_SPEAR)
				.proj(SpotanimID.AKKHA_MAGIC_TRAVEL)
				.impact(SpotanimID.AKKHA_MAGIC_IMPACT)
				.release(2),
			attack("Memory blast", Prayer.NONE, "He vanishes and the floor symbols light up in order, then blasts the rest of the room.",
				"Remember the order and stand in each lit section in turn.")
				.anim(AnimationID.NPC_AKKHA_ATTACK_MAGIC_02_SPEAR),
			attack("Trailing orbs", Prayer.NONE, "Orbs appear on the tiles you walk off, and explode if stepped on.",
				"Stand still, or never walk back over your own path.")
				.npc(NpcID.AKKHA_TRAIL_ORB_BURN, AnimationID.FX_ORB_DUST_IDLE),
			// Unconfirmed: check in game. Memory blast and trailing orbs use his second and
			// third magic casts, so Detonate is likely the first.
			attack("Detonate", Prayer.NONE, "Everyone turns white, then explodes in a plus shape (groups only).",
				"Don't share a row or column with a teammate, or all stack on one tile.")
				.anim(AnimationID.NPC_AKKHA_ATTACK_MAGIC_01_SPEAR),
			attack("Fire corner", Prayer.NONE, "His special attacks in the fire corner burn you, and the burn spreads to people next to you.",
				"Move away from your team while burning.")
				.impact(SpotanimID.AKKHA_BURN),
			attack("Skull corner", Prayer.NONE, "His special attacks in the skull corner hit you quickly and lower your combat stats.",
				"Avoid taking hits in the skull corner.")
				.impact(SpotanimID.AKKHA_DARKNESS),
			attack("Lightning", Prayer.NONE, "His special attacks in the lightning corner turn off your protection prayers.",
				"Turn your prayer straight back on.")
				.impact(SpotanimID.AKKHA_LIGHTNING),
			attack("Ice corner", Prayer.NONE, "His special attacks in the ice corner slow your attacks for a while.",
				"The least harmful corner; run here if you can't avoid a hit.")
				.impact(SpotanimID.AKKHA_FREEZE),
			attack("Unstable orbs", Prayer.NONE, "At the end he hides in a corner and sends white orbs rolling across the room.",
				"Walk round the orbs, then hit him with melee until he moves corner.")
				.npc(NpcID.AKKHA_ENRAGE_ORB, AnimationID.FX_ORB_DUST_IDLE)
				.impact(SpotanimID.AKKHA_ENRAGE_ORB_IMPACT));
	}

	static Boss akkhaShadow()
	{
		return new Boss("Akkha's shadow", NpcID.AKKHA_SHADOW, AnimationID.NPC_AKKHA_IDLE_SPEAR,
			attack("Shield", Prayer.NONE, "Four shadows appear at 80%, 60%, 40% and 20%; Akkha can't be hurt until one dies.",
				"Kill one shadow, then lead Akkha into that corner.")
				.anim(AnimationID.NPC_AKKHA_SPAWN_SPEAR),
			// Unconfirmed: check in game. The slam is picked by name (his stomp).
			attack("Corner slam", Prayer.NONE, "If its bar fills, it slams its spear and floods its corner with that element.",
				"Kill the shadow before its bar fills, or leave that corner.")
				.anim(AnimationID.NPC_AKKHA_ATTACK_STOMP_SPEAR));
	}

	static Boss zebak()
	{
		return new Boss("Zebak", NpcID.TOA_ZEBAK, AnimationID.NPC_ZEBAK01_IDLE,
			attack("Melee", Prayer.MELEE, "A hard bite that can make you bleed; it hits through prayer.",
				"Stay out of his reach.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_MELEE),
			attack("Magic pot", Prayer.MAGIC, "He spits a pot into the air that bursts into red orbs.",
				"Pray Magic when you see the pot.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED)
				.proj(SpotanimID.ZEBAK_MAGE_PROJANIM_INITIAL)
				.impact(SpotanimID.ZEBAK_MAGE_SPLIT)
				.release(2),
			attack("Ranged rock", Prayer.RANGED, "He spits a big rock into the air that shatters into small rocks.",
				"Pray Missiles when you see the rock.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED)
				.proj(SpotanimID.ZEBAK_RANGE_PROJANIM_INITIAL)
				.impact(SpotanimID.ZEBAK_RANGED_SPLIT)
				.release(2),
			attack("Poison spit", Prayer.NONE, "He spits poison pools across the room.",
				"Never stand on poison.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_SPECIAL)
				.proj(SpotanimID.ZEBAK_VOMIT_PROJECTILE0)
				.tiles(SPREAD)
				.release(2),
			attack("Water jugs", Prayer.NONE, "He spits jugs of water that wash away nearby poison when broken.",
				"Push a jug next to the poison and break it.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_SPECIAL)
				.proj(SpotanimID.ZEBAK_WATERJUG_TRAVEL)
				.tiles(new int[]{-2, 2}, new int[]{2, 2})
				.release(2),
			attack("Roar rocks", Prayer.NONE, "Before the roar he spits out big rocks to hide behind.",
				"Clear the poison behind a rock with a jug, ready for the roar.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_SPECIAL)
				.proj(SpotanimID.ZEBAK_SAFESPOT_TRAVEL)
				.tiles(new int[]{-3, 2}, new int[]{0, 2}, new int[]{3, 2})
				.release(2),
			attack("Great roar", Prayer.NONE, "A huge roar that knocks you back and hits very hard.",
				"Stand within three tiles behind one of his rocks.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_ROAR)
				.impact(SpotanimID.ZEBAK_ROAR_WAVE_DUST),
			// The tail is its own NPC; the waves themselves can't be drawn.
			attack("Tidal waves", Prayer.NONE, "He slams his tail and big waves sweep across the room, pushing you along.",
				"Walk through the gaps between the waves.")
				.npc(NpcID.TOA_ZEBAK_TAIL, AnimationID.NPC_ZEBAK02_IDLE)
				.anim(AnimationID.NPC_ZEBAK02_ATTACK_TAIL),
			attack("Blood barrage", Prayer.MAGIC, "With Not Just a Head on, a blood spell heals him and hits harder if players stand together.",
				"Pray Magic and spread out from your team.")
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED)
				.impact(SpotanimID.SPELL_BLOOD_BARRAGE_IMPACT)
				.release(2),
			attack("Blood cloud", Prayer.NONE, "With Not Just a Head on, a cloud of blood chases a player and drains their health.",
				"Keep moving away from it until it fades.")
				.npc(NpcID.TOA_ZEBAK_BLOOD_CLOUD, AnimationID.TOB_BLOOD_SPAWN_IDLE),
			attack("Crocodiles", Prayer.MELEE, "If a wave pushes you into the water, crocodiles bite you.",
				"Pray Melee and climb back up the nearest ramp.")
				.npc(NpcID.TOA_ZEBAK_LANDCROC, AnimationID.CROC_READY)
				.anim(AnimationID.CROC_ATTACK),
			attack("Enraged", Prayer.NONE, "Below a quarter health he attacks much faster but stops his specials.",
				"Keep switching prayers and finish him.")
				.npc(NpcID.TOA_ZEBAK_ENRAGED, AnimationID.NPC_ZEBAK01_IDLE)
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED_ENRAGED)
				.proj(SpotanimID.ZEBAK_RANGE_PROJANIM_INITIAL_ENRAGED)
				.impact(SpotanimID.ZEBAK_RANGED_SPLIT)
				.release(2));
	}

	static Boss baboons()
	{
		return new Boss("Apmeken baboons", NpcID.TOA_PATH_APMEKEN_BABOON_MELEE_1, AnimationID.NPC_MANDRILL_IDLE,
			attack("Brawler", Prayer.MELEE, "A baboon that punches you.",
				"Pray Melee; magic always hits it for your max.")
				.anim(AnimationID.NPC_MANDRILL_ATTACK_MELEE),
			attack("Thrower", Prayer.RANGED, "A baboon that throws things at you.",
				"Pray Missiles; melee always hits it for your max.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_RANGED_1, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_ATTACK_RANGED_01)
				.proj(SpotanimID.TOA_BABOON_RANGED_TRAVEL_1),
			attack("Mage", Prayer.MAGIC, "A baboon that casts a magic bolt.",
				"Pray Magic; ranged always hits it for your max.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_MAGIC_1, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_ATTACK_MAGIC)
				.proj(SpotanimID.TOA_BABOON_MAGIC_TRAVEL_1),
			// Unconfirmed: check in game. The shaman's cast and bolt are picked by name (the
			// second magic set).
			attack("Shaman", Prayer.MAGIC, "Summons baboon thralls, or casts magic that drains your prayer.",
				"Kill or poison it first so it stops summoning.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_SHAMAN, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_ATTACK_MAGIC_02)
				.proj(SpotanimID.TOA_BABOON_MAGIC_TRAVEL_2),
			attack("Thrall", Prayer.MELEE, "A weak baboon that punches and drains a little prayer, even through prayer.",
				"Pray Melee and kill it quickly.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_THRALL, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_ATTACK_MELEE),
			attack("Volatile", Prayer.NONE, "Chases a random player and explodes next to them.",
				"Step away as it reaches you, or kill it from range.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_ZOMBIE, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_EXPLODE)
				.impact(SpotanimID.SPOTANIM_MANDRILL_EXPLODE),
			attack("Cursed", Prayer.NONE, "Wanders about leaving venom pools behind it.",
				"Don't step on its trail; kill it when you can.")
				.npc(NpcID.TOA_PATH_APMEKEN_BABOON_CURSED, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_WALK01));
	}

	static Boss baba()
	{
		return new Boss("Ba-Ba", NpcID.TOA_BABA, AnimationID.NPC_MANDRILL_IDLE,
			attack("Slam", Prayer.MELEE, "A heavy melee hit.",
				"Pray Melee; it blocks all of it.")
				.anim(AnimationID.NPC_BABA_ATTACK_MELEE),
			// Unconfirmed: check in game. Her shockwave uses her melee swipe here.
			attack("Shockwave", Prayer.NONE, "A shadow spreads in front of her, then she slams that area.",
				"Step out of the shadow before she swipes.")
				.anim(AnimationID.NPC_BABA_ATTACK_MELEE),
			// Unconfirmed: check in game. Her rockfall uses her melee swipe here.
			attack("Rockfall", Prayer.NONE, "Rocks fall on every player's tile, plus two big piles of rubble.",
				"Step off your tile as soon as the shadow appears.")
				.anim(AnimationID.NPC_BABA_ATTACK_MELEE)
				.impact(SpotanimID.TOA_BABA_ROCK_FALL),
			attack("Rock throw", Prayer.NONE, "She throws a boulder at every player for huge damage.",
				"Stand next to rubble, a closed coffin or a baboon to block it.")
				.anim(AnimationID.NPC_MANDRILL_ATTACK_RANGED_01)
				.proj(SpotanimID.TOA_BABA_RANGED_TRAVEL)
				.release(2),
			attack("Baboons", Prayer.RANGED, "She calls baboons that throw things and try to open the coffins.",
				"Kill them before they open a coffin; any hit kills one.")
				.npc(NpcID.TOA_BABA_BABOON, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_MANDRILL_ATTACK_RANGED_01)
				.proj(SpotanimID.TOA_BABOON_RANGED_TRAVEL_2),
			// The coffin is scenery and can't be drawn, so the blast comes from Ba-Ba here.
			attack("Open coffin", Prayer.NONE, "An opened coffin keeps firing energy across the floor in front of it.",
				"Stay out of the cone in front of open coffins.")
				.proj(SpotanimID.TOA_BABA_SKULL_PROJ)
				.tiles(SPREAD),
			// Unconfirmed: check in game. The scream animation is picked by name (her jump).
			attack("Scream", Prayer.NONE, "At two-thirds and one-third health she leaps to her throne and screams you to the far side.",
				"Get ready for the rolling boulders.")
				.anim(AnimationID.NPC_MANDRILL_ATTACK_SPECIAL_JUMP01),
			// Unconfirmed: check in game. The throw animation is picked by name; the
			// projectile is the rolling boulder.
			attack("Boulders", Prayer.NONE, "Rows of boulders roll down at you; one in each row is cracked.",
				"Break the cracked boulder with ranged and walk through the gap.")
				.anim(AnimationID.NPC_MANDRILL_ATTACK_SPECIAL_RANGED01)
				.proj(SpotanimID.TOA_BABA_BALLS_TRAVEL)
				.tiles(SPREAD)
				.release(2));
	}

	static Boss wardensPhase1()
	{
		return new Boss("Wardens: phase 1", NpcID.TOA_WARDENS_P1_OBELISK_NPC, AnimationID.FX_OBELISK_WARDENS_PHASE01_IDLE01,
			attack("Energy orbs", Prayer.NONE, "The obelisk sends orbs along the floor channels to charge both Wardens.",
				"Stand beside a channel to block orbs; each one hits you for a little.")
				.anim(AnimationID.FX_OBELISK_WARDENS01_CAST),
			attack("Small shot", Prayer.NONE, "A small ball of energy (blue warning) flies at each player.",
				"In a group, spread out so it only hits you.")
				.npc(NpcID.TOA_WARDEN_ELIDINIS_PHASE1, AnimationID.NPC_WARDENS_DORMANT01)
				.proj(SpotanimID.SPOTANIM_WARDENS_PHASE01_BALL01),
			attack("Big shot", Prayer.NONE, "A large ball of energy (orange warning) flies at the team.",
				"In a group, stack together to share the damage.")
				.npc(NpcID.TOA_WARDEN_TUMEKEN_PHASE1, AnimationID.NPC_WARDENS_DORMANT01)
				.proj(SpotanimID.SPOTANIM_WARDENS_PHASE01_BALL02),
			// The floating pyramids are scenery and can't be drawn. Unconfirmed: check in game.
			// This light strike is also seen in phase 2, so it may not be the pyramids' own.
			attack("Pyramids", Prayer.NONE, "Small floating pyramids spread out and fire beams of light at the floor.",
				"Keep moving off the lit tiles.")
				.impact(SpotanimID.SPOTANIM_WARDENS01_DRONESTRIKE01_FIRE01));
	}

	static Boss elidinisWarden()
	{
		return new Boss("Elidinis' Warden", NpcID.TOA_WARDEN_ELIDINIS_PHASE2_RANGE, AnimationID.NPC_WARDENS_IDLE01,
			phase2Attacks("It stays back and only moves if you go too far.",
				NpcID.TOA_WARDEN_ELIDINIS_PHASE2_EXPOSED));
	}

	static Boss tumekensWarden()
	{
		return new Boss("Tumeken's Warden", NpcID.TOA_WARDEN_TUMEKEN_PHASE2_MAGE, AnimationID.NPC_WARDENS_IDLE01,
			phase2Attacks("It walks right up to you, so keep Melee on when it's close.",
				NpcID.TOA_WARDEN_TUMEKEN_PHASE2_EXPOSED));
	}

	/** Both phase 2 Wardens attack the same way. */
	private static Attack[] phase2Attacks(String meleeTip, int exposedNpc)
	{
		return new Attack[]{
			attack("Melee", Prayer.MELEE, "A melee swing if you're right next to it.", meleeTip)
				.anim(AnimationID.NPC_WARDENS_MELEE01),
			attack("Magic skull", Prayer.MAGIC, "It raises its blade and fires a red skull.",
				"Pray Magic; damage is only dealt when it lands.")
				.anim(AnimationID.NPC_WARDENS_MAGIC01)
				.proj(SpotanimID.FX_WARDENS_BOMB01)
				.impact(SpotanimID.TOA_WARDENS_MAGIC_IMPACT)
				.release(2),
			attack("Ranged skull", Prayer.RANGED, "It rears back and fires a plain skull.",
				"Pray Missiles; damage is only dealt when it lands.")
				.anim(AnimationID.NPC_WARDENS_RANGED01)
				.proj(SpotanimID.PROJECTILE_WARDEN_RANGED01)
				.release(2),
			attack("Divine: melee", Prayer.MELEE, "Above 55% health it turns off your prayers, then fires a red scimitar.",
				"Turn on Protect from Melee before it lands.")
				.anim(AnimationID.NPC_WARDENS_MAGIC01)
				.proj(SpotanimID.TOA_WARDENS_PRAYER_MELEE_TRAVEL)
				.impact(SpotanimID.TOA_WARDENS_PRAYER_MELEE_IMPACT)
				.release(2),
			attack("Divine: ranged", Prayer.RANGED, "Above 55% health it turns off your prayers, then fires a white arrow.",
				"Turn on Protect from Missiles before it lands.")
				.anim(AnimationID.NPC_WARDENS_MAGIC01)
				.proj(SpotanimID.TOA_WARDENS_PRAYER_RANGED_TRAVEL)
				.impact(SpotanimID.TOA_WARDENS_PRAYER_RANGED_IMPACT)
				.release(2),
			attack("Divine: magic", Prayer.MAGIC, "Above 55% health it turns off your prayers, then fires a blue spell.",
				"Turn on Protect from Magic before it lands.")
				.anim(AnimationID.NPC_WARDENS_MAGIC01)
				.proj(SpotanimID.TOA_WARDENS_PRAYER_MAGIC_TRAVEL)
				.impact(SpotanimID.TOA_WARDENS_PRAYER_MAGIC_IMPACT)
				.release(2),
			attack("Imprisonment", Prayer.NONE, "Below 55% health it fires a dark shot that traps you in stone.",
				"Move off your tile; it lands where you were.")
				.anim(AnimationID.NPC_WARDENS_MAGIC01)
				.proj(SpotanimID.TOA_WARDENS_ENTOMB_TRAVEL)
				.impact(SpotanimID.TOA_WARDENS_ENTOMB_END)
				.release(2),
			attack("Core exposed", Prayer.NONE, "When its balance bar fills it kneels and drops its core.",
				"Hit the core with your best melee weapon while it's out.")
				.npc(exposedNpc, AnimationID.NPC_WARDENS_KNEELING01)
				.anim(AnimationID.NPC_WARDENS_KNEEL01)
		};
	}

	static Boss obeliskPhase2()
	{
		// The beams are part of the obelisk's own animation.
		return new Boss("Wardens: obelisk", NpcID.TOA_WARDENS_P2_OBELISK_NPC, AnimationID.FX_OBELISK_WARDENS01_CHARGE,
			attack("Closing beams", Prayer.NONE, "Red lightning, then beams fire out and sweep back in to the obelisk.",
				"Stand in the quarter opposite where the beams start.")
				.anim(AnimationID.FX_OBELISK_WARDENS02_BEAM)
				.impact(SpotanimID.SPOTANIM_WARDENS01_DRONESTRIKE01_FIRE01)
				.release(2),
			attack("Windmill beam", Prayer.NONE, "Orange lightning, then beams turn round the room like a windmill.",
				"Watch the floor glow and step out of the beam's way.")
				.anim(AnimationID.FX_OBELISK_WARDENS02_SWEEP)
				.impact(SpotanimID.SPOTANIM_AMASCUT01_STRIKE01)
				.release(2),
			attack("Skull bombs", Prayer.NONE, "Yellow lightning, then red skulls land and strike lightning around them.",
				"Stand one or two tiles straight out from a skull, not diagonal.")
				.anim(AnimationID.FX_OBELISK_WARDENS02_BOMB)
				.proj(SpotanimID.FX_WARDENS_BOMB02)
				.tiles(new int[]{0, 2}, new int[]{-3, -1}, new int[]{3, -1})
				.impact(SpotanimID.WARDENS_LIGHTNING)
				.release(2));
	}

	static Boss wardensPhase3()
	{
		return new Boss("Wardens: phase 3", NpcID.TOA_WARDEN_ELIDINIS_PHASE3, AnimationID.NPC_WARDENS_IDLE05,
			// The game's names for the arm animations are the opposite of the side raised.
			attack("Slam right", Prayer.NONE, "It raises the floor on its right side.",
				"Stand at least a tile to its left of the centre.")
				.anim(AnimationID.NPC_WARDENS_ATTACKLEFT01),
			attack("Slam left", Prayer.NONE, "It raises the floor on its left side.",
				"Stand at least a tile to its right of the centre.")
				.anim(AnimationID.NPC_WARDENS_ATTACKRIGHT01),
			attack("Slam both", Prayer.NONE, "It slams both sides of the floor at once.",
				"Stand in the middle, right in front of its face.")
				.anim(AnimationID.NPC_WARDENS_ATTACKCENTER01),
			attack("Charging", Prayer.NONE, "At 80%, 60%, 40% and 20% it stops and starts charging energy siphons.",
				"Get ready to run to the siphons.")
				.npc(NpcID.TOA_WARDEN_ELIDINIS_PHASE3_CHARGING, AnimationID.NPC_WARDENS_CHARGING01)
				.anim(AnimationID.NPC_WARDENS_CHARGE01),
			attack("Siphons", Prayer.NONE, "Siphons appear on the floor; any left alone explode in a huge shockwave.",
				"Hit every siphon with melee so it turns back to the Warden.")
				.npc(NpcID.WARDENS_P3_ORB_BLUE, AnimationID.FX_WARDENS_ENERGY_GROUNDED01),
			attack("Akkha: magic", Prayer.MAGIC, "With Elidinis' Warden, Akkha's phantom joins in and fires magic blasts.",
				"Pray Magic while you hit the Warden.")
				.npc(NpcID.TOA_WARDENS_AKKHA, AnimationID.NPC_AKKHA_IDLE_SPEAR)
				.anim(AnimationID.NPC_AKKHA_ATTACK_MAGIC_SPEAR)
				.proj(SpotanimID.AKKHA_MAGIC_TRAVEL)
				.impact(SpotanimID.AKKHA_MAGIC_IMPACT)
				.release(2),
			attack("Akkha: ranged", Prayer.RANGED, "Akkha's phantom can also fire sand blasts.",
				"Pray Missiles when it switches style.")
				.npc(NpcID.TOA_WARDENS_AKKHA, AnimationID.NPC_AKKHA_IDLE_SPEAR)
				.anim(AnimationID.NPC_AKKHA_ATTACK_RANGED_SPEAR)
				.proj(SpotanimID.AKKHA_RANGED_TRAVEL)
				.release(2),
			attack("Kephri", Prayer.NONE, "With Elidinis' Warden, Kephri's phantom lobs fireballs onto shadows.",
				"Step off the shadow before it lands.")
				.npc(NpcID.TOA_WARDENS_KEPHRI, AnimationID.NPC_KEPHRI_IDLE)
				.anim(AnimationID.NPC_KEPHRI_ATTACK_MAGIC_RADIAL)
				.proj(SpotanimID.VORKATH_AREA_TRAVEL_SMALL)
				.impact(SpotanimID.VFX_SCARAB_EXPLOSION01)
				.release(2),
			attack("Zebak: magic", Prayer.MAGIC, "With Tumeken's Warden, Zebak's phantom spits pots of red orbs.",
				"Pray Magic when you see the pot.")
				.npc(NpcID.TOA_WARDENS_ZEBAK, AnimationID.NPC_ZEBAK01_IDLE)
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED)
				.proj(SpotanimID.ZEBAK_MAGE_PROJANIM_SPLIT)
				.release(2),
			attack("Zebak: ranged", Prayer.RANGED, "Zebak's phantom also spits rocks that shatter into small rocks.",
				"Pray Missiles when you see the rock.")
				.npc(NpcID.TOA_WARDENS_ZEBAK, AnimationID.NPC_ZEBAK01_IDLE)
				.anim(AnimationID.NPC_ZEBAK01_ATTACK_RANGED)
				.proj(SpotanimID.ZEBAK_RANGED_FRAGMENT01)
				.release(2),
			// Unconfirmed: check in game. The phantom's swipe is picked from Ba-Ba's own.
			attack("Ba-Ba", Prayer.NONE, "With Tumeken's Warden, Ba-Ba's phantom drops rocks on your tile.",
				"Step off your tile as soon as the shadow appears.")
				.npc(NpcID.TOA_WARDENS_BABA, AnimationID.NPC_MANDRILL_IDLE)
				.anim(AnimationID.NPC_BABA_ATTACK_MELEE)
				.impact(SpotanimID.TOA_BABA_ROCK_FALL)
				.release(2),
			attack("Enraged", Prayer.NONE, "At 5% it heals 20% of its health and shakes as the floor falls away.",
				"Keep hitting it and move forward as the rows fall.")
				.anim(AnimationID.NPC_WARDENS_ENRAGING01),
			attack("Lightning", Prayer.NONE, "While enraged, lightning strikes the floor where shadows grow.",
				"Step off the growing shadows.")
				.anim(AnimationID.NPC_WARDENS_ENRAGED01)
				.impact(SpotanimID.WARDENS_LIGHTNING),
			attack("Phantom", Prayer.NONE, "Amascut's phantom eats the floor one row at a time from the back.",
				"Stay near the Warden as the room shrinks.")
				.npc(NpcID.TOA_AMASCUT_P3_ENRAGE, AnimationID.NPC_AMASCUT_GIANT01_SUCK01));
	}
}
