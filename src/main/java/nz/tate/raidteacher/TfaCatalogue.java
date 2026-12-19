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
import java.awt.Color;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prayer;
import nz.tate.raidteacher.Catalogue.Raid;

/**
 * The Fractured Archive. Which animation, projectile and impact each attack uses comes from
 * packet captures of real fights and from open-source TFA plugins; the rest is marked.
 */
final class TfaCatalogue
{
	// The tiles round the viewer, for attacks that cover an area.
	private static final int[][] AROUND = {{0, 0}, {-1, 0}, {1, 0}, {0, 1}, {0, -1}, {-1, 1}, {1, 1}, {-1, -1}, {1, -1}};
	private static final Color FIRE = new Color(255, 120, 30);
	private static final Color VOID = new Color(170, 80, 230);

	private TfaCatalogue()
	{
	}

	static Raid raid()
	{
		return new Raid("The Fractured Archive", "TFA",
			archiveGuardian(),
			ezekiel(),
			borkAndSmorks(),
			moia(),
			dreadnoth(),
			dagonhai(),
			xarth(),
			ocellusPhase1(),
			ocellusPhase2(),
			ocellusPhase3(),
			ocellusPhase4());
	}

	static Boss archiveGuardian()
	{
		return new Boss("Archive Guardian", NpcID.TFA_GUARDIAN, AnimationID.NPC_ARCHIVE_GUARDIAN_IDLE01,
			attack("Rock throw", Prayer.RANGED, "It throws rocks that hit everyone in front of it.",
				"Pray Missiles; only the tank should stand in front of it.")
				.anim(AnimationID.NPC_ARCHIVE_GUARDIAN_RANGE_ATTACK01)
				.proj(SpotanimID.VFX_GUARDIAN_RANGED_PROJANIM01)
				.impact(SpotanimID.VFX_GUARDIAN_RANGED_HITANIM01)
				.release(2),
			attack("Mushrooms", Prayer.NONE, "It grows two mushrooms near you that burst and poison anyone next to them.",
				"Stack with your team, and pop them by stepping next to one then two tiles away.")
				.anim(AnimationID.NPC_ARCHIVE_GUARDIAN_SPECIAL_ATTACK01)
				.tiles(new int[]{1, 0}, new int[]{-3, 2})
				.tileColour(new Color(120, 200, 60)),
			attack("Slam", Prayer.NONE, "If you walk under it, it slams down for heavy damage.",
				"Step under it just before it attacks, then straight back out to dodge.")
				.anim(AnimationID.NPC_ARCHIVE_GUARDIAN_MELEE_ATTACK01),
			attack("Grounded", Prayer.NONE, "Break its shield and it crashes to the floor, hitting anyone next to it.",
				"Stand one tile away as it lands, then hit it with melee.")
				.npc(NpcID.TFA_GUARDIAN_UNSHIELDED, AnimationID.NPC_ARCHIVE_GUARDIAN_GROUND_IDLE01)
				.anim(AnimationID.NPC_ARCHIVE_GUARDIAN_IDLE_TO_GROUND01),
			attack("Vines", Prayer.MELEE, "While it's grounded, vines grow behind each player and lash the tiles round them three times.",
				"Pray Melee and keep circling the boss with your team.")
				.npc(NpcID.ARCHIVE_GUARDIAN_TENTACLE, AnimationID.NPC_GUARDIAN_ARCHIVE_TENTACLE_IDLE01)
				.anim(AnimationID.NPC_GUARDIAN_ARCHIVE_TENTACLE_ATTACK01),
			attack("Hyper beam", Prayer.MAGIC, "Below a third of its health it fires a beam at one player that can kill.",
				"Everyone stacks on that player's tile to share it; Protect from Magic only softens it.")
				.anim(AnimationID.NPC_ARCHIVE_GUARDIAN_ENRAGED_PHASE01));
	}

	static Boss ezekiel()
	{
		return new Boss("Ezekiel", NpcID.TFA_EZEKIEL, AnimationID.NPC_EZEKIEL_IDLE01,
			attack("Cleave", Prayer.MELEE, "A wide sword swing that hits every side of him but his back.",
				"Only the tank stands in front; everyone else goes directly behind him.")
				.anim(AnimationID.NPC_EZEKIEL_MELEE01)
				.impact(SpotanimID.TFA_WAVE_DUST),
			attack("Magic", Prayer.MAGIC, "If he can't reach the tank, he blasts everyone with magic.",
				"Pray Magic, and tank him up close so he doesn't use it.")
				.anim(AnimationID.NPC_EZEKIEL_MAGIC01)
				.impact(SpotanimID.EZEKIEL_MAGIC_ATTACK_IMPACT_VFX01),
			attack("Star", Prayer.NONE, "The floor round him erupts twice in a star shape.",
				"Move two tiles away diagonally before it goes off.")
				.anim(AnimationID.NPC_EZEKIEL_SPECIAL01)
				.impact(SpotanimID.VFX_EZEKIEL_STAR_EXPLOSION01)
				.tiles(AROUND)
				.release(3),
			attack("Swords", Prayer.NONE, "Three or four swords appear at the edges and fly across the room.",
				"Lead Ezekiel into a sword's path, and step out of it on the last tick.")
				.npc(NpcID.TFA_EZEKIEL_SWORD, AnimationID.VFX_EZEKIAL_SWORD_SPIN),
			attack("Sword hit", Prayer.NONE, "A sword that flies through him stuns him and hurts him.",
				"Charge the swords with wind spells first for more damage.")
				.npc(NpcID.TFA_EZEKIEL, AnimationID.NPC_EZEKIEL_WEAKEN01)
				.anim(AnimationID.NPC_EZEKIEL_IDLE_TO_WEAKEN01),
			attack("Heal", Prayer.NONE, "If every sword misses him, he heals and gets stronger.",
				"Always line up at least one sword with him.")
				.anim(AnimationID.NPC_EZEKIEL_HEAL01),
			attack("Lightning", Prayer.NONE, "Below a third he traps you in the middle and strikes the floor with lightning.",
				"Watch which sword isn't struck and step to the back tile in line with it.")
				.npc(NpcID.TFA_EZEKIEL, AnimationID.NPC_EZEKIEL_FINALE_LOOP01)
				.anim(AnimationID.NPC_EZEKIEL_FINALE01)
				.impact(SpotanimID.VFX_EZEKIEL_FINALE_IMPACT_MEDIUM01)
				.release(3));
	}

	static Boss borkAndSmorks()
	{
		return new Boss("Bork and Smorks", NpcID.TFA_BORK, AnimationID.NPC_BORK_IDLE01,
			attack("Drum", Prayer.MELEE, "Bork beats his drum twice and debris hits the tiles round him.",
				"Pray Melee, and step back after the first beat to dodge the second.")
				.anim(AnimationID.NPC_BORK_GONG_MELEE01)
				.impact(SpotanimID.TFA_WAVE_DUST_SHORT),
			attack("Smork ranged", Prayer.RANGED, "The Smorks fire a spray of tools at everyone but Bork's target.",
				"Pray Missiles if you're not tanking Bork.")
				.npc(NpcID.TFA_SMORK, AnimationID.NPC_SMORK_IDLE01)
				.anim(AnimationID.NPC_SMORK_CANNON_ATTACK01)
				.proj(SpotanimID.VFX_SMORK_RANGE_ATTACK_PROJANIM01)
				// Unconfirmed: check in game. Picked by name.
				.impact(SpotanimID.VFX_SMORK_RANGE_PLAYER_SPOTANIM01),
			attack("Smork magic", Prayer.MAGIC, "The Smorks throw a bundle of potions at everyone but Bork's target.",
				"Pray Magic; they often fire the same style a few times in a row.")
				.npc(NpcID.TFA_SMORK, AnimationID.NPC_SMORK_IDLE01)
				.anim(AnimationID.NPC_SMORK_CANNON_ATTACK01)
				.proj(SpotanimID.VFX_SMORK_MAGE_ATTACK_PROJANIM01)
				// Unconfirmed: check in game. Picked by name.
				.impact(SpotanimID.VFX_SMORK_MAGIC_HIT_SPOTANIM01),
			attack("Napalm", Prayer.NONE, "After a shout, a fire bomb lands on you and leaves burning tiles behind.",
				"Step off the tile, and stand at the edge so the fire doesn't block your team.")
				.npc(NpcID.TFA_SMORK, AnimationID.NPC_SMORK_IDLE01)
				.anim(AnimationID.NPC_SMORK_CANNON_ATTACK01)
				.proj(SpotanimID.VFX_SMORK_NAPALM_FIRE_PROJANIM01)
				.tiles(AROUND)
				.tileColour(FIRE)
				.impact(SpotanimID.VFX_SMORK_NAPALM_FIRE_SPOTANIM01),
			attack("Big bomb", Prayer.NONE, "\"Big bomb!\": a cannonball that stuns Bork if it lands on him.",
				"Tank Bork under its shadow so he's stunned and takes full hits.")
				.npc(NpcID.TFA_SMORK, AnimationID.NPC_SMORK_IDLE01)
				.anim(AnimationID.NPC_SMORK_BIG_CANNON_ATTACK01)
				.proj(SpotanimID.CANNONBALL_TRAVEL_BIG)
				.release(2),
			attack("Stomp", Prayer.NONE, "After the big bomb, Bork stomps four times and hits the whole room.",
				"Hide behind the Smorks' cart; they don't attack while he stomps.")
				.anim(AnimationID.NPC_BORK_ENRAGED_STOMP_ATTACK01)
				.impact(SpotanimID.TFA_WAVE_DUST_SHORT),
			// Unconfirmed: check in game. No recording has the Smorks dying first.
			attack("Smorks dead", Prayer.NONE, "Kill the Smorks first and Bork stomps the whole room nonstop.",
				"Bring the Smorks low, then kill Bork before them.")
				.anim(AnimationID.NPC_BORK_ENRAGED_GONG_ATTACK01)
				.impact(SpotanimID.TFA_WAVE_DUST_SHORT));
	}

	static Boss moia()
	{
		return new Boss("Moia", NpcID.TFA_MOIA, AnimationID.MOIA_IDLE01,
			attack("Daggers", Prayer.RANGED, "Her main attack: a dagger thrown at everyone that lands almost at once.",
				"Keep Protect from Missiles on most of the fight.")
				.anim(AnimationID.MOIA_PROJECTILE_ATTACK01)
				.proj(SpotanimID.MOIA_DAGGER),
			attack("Magic blade", Prayer.MAGIC, "She teleports to another side and throws a slow blue blade at everyone.",
				"Switch to Protect from Magic when she throws it.")
				.anim(AnimationID.MOIA_PROJECTILE_ATTACK01)
				.proj(SpotanimID.MOIA_DAGGER_MAGIC)
				.impact(SpotanimID.MOIA_DAGGER_MAGIC_IMPACT),
			attack("Smoke spell", Prayer.NONE, "She infects one player with a cough that hurts more each time and spreads.",
				"Move a tile away from your team until the four coughs end.")
				.anim(AnimationID.MOIA_DAGGER_ATTACK01)
				.proj(SpotanimID.MOIA_INFECT_ATTACK_PROJANIM),
			attack("Binder", Prayer.MELEE, "Undead binders hit from two tiles away and walk round the room.",
				"Camp a corner and kill the binder that's about to walk into it.")
				.npc(NpcID.TFA_MOIA_MINION, AnimationID.MOIA_MINION_IDLE)
				.anim(AnimationID.MOIA_MINION_ATTACK),
			// Unconfirmed: check in game. The slam's animation isn't recorded; her chant is shown.
			attack("Arena slam", Prayer.NONE, "If nine binders are up, she slams the room and heals.",
				"Keep killing binders so it never gets to nine.")
				.anim(AnimationID.MOIA_CHANT01),
			attack("Binder blast", Prayer.NONE, "Enraged, she powers up her binders, then blasts you for each one left.",
				"Kill as many binders as you can before her timer runs out.")
				.anim(AnimationID.MOIA_CHANT01)
				.impact(SpotanimID.MOIA_CHANT_PLAYER_EXPLODE)
				.release(2));
	}

	static Boss dreadnoth()
	{
		return new Boss("Dreadnoth", NpcID.TFA_JELLY_BOSS, AnimationID.DREADNOTH_IDLE01,
			attack("Melee", Prayer.NONE, "A slow crawl, then a heavy hit that goes through Protect from Melee.",
				"Keep him frozen or bound, and never let him reach you.")
				.anim(AnimationID.DREADNOTH_MELEE01),
			attack("Slam", Prayer.MELEE, "At 85%, 65% and 45% he slams the room and leaves pools of blood.",
				"Pray Melee for the slam, then keep off the red pools.")
				.anim(AnimationID.DREADNOTH_JUMP01)
				.impact(SpotanimID.ROCKFALL),
			attack("Jelly shots", Prayer.RANGED, "Right after each slam he fires three blobs of jelly at everyone.",
				"Switch to Protect from Missiles straight after the slam.")
				.anim(AnimationID.DREADNOTH_JUMP01)
				.proj(SpotanimID.VFX_DREADNOTH_RANGED_PROJ01),
			attack("Blobs", Prayer.NONE, "Blobs land round each player and hatch into jellies.",
				"Huddle in a corner so the jellies spawn together.")
				.impact(SpotanimID.JELLY_SPAWNING_IDLE)
				.tiles(AROUND)
				.tileColour(new Color(220, 60, 60)),
			attack("Jelly", Prayer.MELEE, "Jellies hit with melee; prayer turns their damage into prayer drain.",
				"Pray Melee and clear them with area attacks before the next slam.")
				.npc(NpcID.TFA_JELLY_MINION, AnimationID.JELLY_READY)
				.anim(AnimationID.JELLY_ATTACK),
			attack("Leap", Prayer.MELEE, "Below 25% he leaps on a player, slams, and fires jelly that leaves blood.",
				"Keep moving; pray Melee for the slam, then Missiles.")
				.anim(AnimationID.DREADNOTH_JUMP02)
				.proj(SpotanimID.VFX_DREADNOTH_RANGED_PROJ02)
				.tiles(new int[]{0, 0})
				.tileColour(new Color(220, 60, 60))
				.impact(SpotanimID.ROCKFALL)
				.release(2));
	}

	static Boss dagonhai()
	{
		return new Boss("The Dagon'hai", NpcID.TFA_DAGONHAI_LEADER, AnimationID.NPC_DAGONHAI_IDLE_01,
			attack("Rock throw", Prayer.RANGED, "The Elder throws a rock at his target and anyone next to them.",
				"Pray Missiles; the tank keeps him away from the team.")
				.anim(AnimationID.NPC_DAGONHAI_ATTACK_RANGED_01)
				.proj(SpotanimID.VFX_PROJANIM_DAGONHAI_ATTACK_RANGED_01)
				.impact(SpotanimID.VFX_HITANIM_DAGONHAI_ATTACK_RANGED_01)
				.release(2),
			attack("Water Surge", Prayer.MAGIC, "The Elder casts Water Surge at his target and anyone next to them.",
				"Pray Magic; it's slow, so you can switch after he casts.")
				.anim(AnimationID.NPC_DAGONHAI_ATTACK_MAGIC_01)
				.proj(SpotanimID.WATERSURGE_TRAVEL)
				// Unconfirmed: check in game. The surge's own impact is assumed.
				.impact(SpotanimID.WATERSURGE_IMPACT)
				.release(2),
			attack("Channel", Prayer.NONE, "A Dagon'hai shouts and channels an element into the ritual.",
				"Hit them with a spell of that element to stun them.")
				.anim(AnimationID.NPC_DAGONHAI_CHARGE_CAULDRON_IDLE_01),
			// Unconfirmed: check in game. The throws are numbered by monk; which monk is 01 is a guess.
			attack("Zammy tome", Prayer.NONE, "A monk throws a Zamorak book down a lit lane: the catcher burns, fire rains round them.",
				"Block it by standing in the lane, away from your team.")
				.npc(NpcID.TFA_DAGONHAI_MINION_1, AnimationID.NPC_DAGONHAI_IDLE_02)
				.anim(AnimationID.NPC_DAGONHAI_THROW_BOOK_ZAMORAK_01)
				.proj(SpotanimID.VFX_DAGONHAI_THROW_BOOK_PROJECTILE_ZAMORAK_01)
				.impact(SpotanimID.VFX_DAGONHAI_CAULDRON_ATTACK_ZAMORAK_AOE_ATTACK_01)
				.release(4),
			attack("Bandos tome", Prayer.NONE, "A Bandos book: the catcher takes a big hit and a shockwave spreads out.",
				"Block it, and teammates step over the shockwave as it passes.")
				.npc(NpcID.TFA_DAGONHAI_MINION_1, AnimationID.NPC_DAGONHAI_IDLE_02)
				.anim(AnimationID.NPC_DAGONHAI_THROW_BOOK_BANDOS_01)
				.proj(SpotanimID.VFX_DAGONHAI_THROW_BOOK_PROJECTILE_BANDOS_01)
				.impact(SpotanimID.VFX_DAGONHAI_CAULDRON_ATTACK_BANDOS_AOE_ATTACK_01)
				.release(4),
			attack("Sara tome", Prayer.NONE, "A Saradomin book heals; lightning strikes blue tiles and heals on yellow.",
				"Often let this one through to heal the team, and stand on the yellow tiles.")
				.npc(NpcID.TFA_DAGONHAI_MINION_1, AnimationID.NPC_DAGONHAI_IDLE_02)
				.anim(AnimationID.NPC_DAGONHAI_THROW_BOOK_SARADOMIN_01)
				.proj(SpotanimID.VFX_DAGONHAI_THROW_BOOK_PROJECTILE_SARADOMIN_01)
				.impact(SpotanimID.TFA_DAGONHAI_SARADOMIN_HEAL_LIGHTNING)
				.release(4),
			attack("Rifts", Prayer.NONE, "Breaking their shield opens demonic rifts in a corner that let imps through.",
				"Stand next to the rifts to close them, at a cost of some prayer.")
				.npc(NpcID.TFA_DAGONHAI_RIFT, AnimationID.DEATH_OFFICE_PORTAL_ROUND_GOTR),
			attack("Imp", Prayer.MELEE, "Imps from the rifts chase random players.",
				"Pray Melee and kill them; the killer's next hit does a third more.")
				.npc(NpcID.TFA_DAGONHAI_DEMON, AnimationID.LEAGUES_6_THRALL_IMP_MELEE_IDLE)
				.anim(AnimationID.LEAGUES_6_THRALL_IMP_MELEE_ATTACK_SILENT),
			// Unconfirmed: check in game. The projectile is picked by name.
			attack("Ritual done", Prayer.NONE, "Miss four disruptions and all three blast everyone through prayer.",
				"Don't let it happen: stun channels and block the books.")
				.anim(AnimationID.NPC_DAGONHAI_ATTACK_MAGIC_GUTHIX_04)
				.proj(SpotanimID.VFX_DAGONHAI_ATTACK_MAGIC_04_PROJANIM)
				.release(2));
	}

	static Boss xarth()
	{
		return new Boss("Xarth", NpcID.TFA_XARTH, AnimationID.XARTH_IDLE_01,
			attack("Fireball", Prayer.MAGIC, "In phase 1 he throws fireballs that burn you; some damage gets through prayer.",
				"Pray Magic and take turns tanking so the burns spread out.")
				.anim(AnimationID.XARTH_ATTACK_MAGIC_01)
				.proj(SpotanimID.LUC2_UNDEAD_DEMON_FIREBALL_PROJ_BIG)
				.impact(SpotanimID.LUC2_UNDEAD_DEMON_FIREBALL_IMPACT),
			attack("Melee", Prayer.MELEE, "A claw swipe if you're next to him that can make you bleed.",
				"Pray Melee, and step back when he fires to dodge it.")
				.anim(AnimationID.XARTH_ATTACK_MELEE_01)
				.impact(SpotanimID.LUC2_UNDEAD_DEMON_MELEE_SPOT),
			attack("Bind", Prayer.NONE, "He binds everyone and drops two fireballs round each player.",
				"Wait out the bind, then step off the shadows.")
				.anim(AnimationID.XARTH_ATTACK_AOE_01)
				.proj(SpotanimID.VFX_XARTH_AOE_PROJANIM_01)
				.tiles(new int[]{0, 0}, new int[]{1, 0})
				.tileColour(FIRE)
				.impact(SpotanimID.VFX_XARTH_AOE_HITANIM_01)
				.release(2),
			attack("Flame blast", Prayer.NONE, "Right after the bind he blasts the room and burns anyone in the open.",
				"Everyone hides behind the same rubble pillar.")
				.anim(AnimationID.XARTH_ATTACK_FLAME_BLAST_01),
			attack("Fire floor", Prayer.NONE, "After the third blast the room catches fire and burning tiles stay.",
				"Don't stand on the flames; each one adds a burn.")
				.impact(SpotanimID.VFX_VMQ4_ENNIUS_FIRE_EXPLOSION),
			attack("Ranged", Prayer.RANGED, "In phase 2 he fires a slow fiery shot instead of magic.",
				"Pray Missiles; you can switch after you see it fired.")
				.anim(AnimationID.XARTH_ATTACK_RANGED_01)
				.proj(SpotanimID.VFX_XARTH_ATTACK_RANGED_PROJECTILE_01)
				.impact(SpotanimID.VFX_XARTH_ATTACK_RANGED_HITANIM_01)
				.release(2),
			attack("Corpses", Prayer.NONE, "He raises corpses at the edges that walk to him and heal him.",
				"Freeze them with ice or water spells, then kill them.")
				.npc(NpcID.TFA_XARTH_CORPSE, AnimationID.XARTH_CORPSE_WALK_01));
	}

	static Boss ocellusPhase1()
	{
		return new Boss("Ocellus: phase 1", NpcID.TFA_OCELLUS_P1, AnimationID.NPC_OCELLUS_PHASE1_IDLE,
			attack("Fire (ranged)", Prayer.RANGED, "As he walks to a corner he fires orange shots at everyone.",
				"Pray Missiles; he keeps the same element for the whole walk.")
				.anim(AnimationID.NPC_OCELLUS_PHASE1_BASIC_PROJECTILE_START)
				.proj(SpotanimID.VFX_OCELLUS_FIRE_ATTACK01_PROJANIM)
				// Unconfirmed: check in game. Picked by name.
				.impact(SpotanimID.VFX_OCELLUS_FIRE_ATTACK01_IMPACTANIM),
			attack("Water (magic)", Prayer.MAGIC, "Or he fires blue water shots at everyone.",
				"Pray Magic; check the colour of each walk's first shot.")
				.anim(AnimationID.NPC_OCELLUS_PHASE1_BASIC_PROJECTILE_START)
				.proj(SpotanimID.VFX_OCELLUS_WATER_ATTACK01_PROJANIM)
				// Unconfirmed: check in game. Picked by name.
				.impact(SpotanimID.VFX_OCELLUS_WATER_ATTACK01_IMPACTANIM),
			attack("Cracks", Prayer.NONE, "At a corner, seven cracks grow towards him to feed him energy.",
				"The whole team stands on each crack before it closes.")
				.anim(AnimationID.NPC_OCELLUS_PHASE1_CHARGE)
				.tiles(new int[]{0, 0}, new int[]{0, 1}, new int[]{0, 2}, new int[]{0, -1}, new int[]{0, -2})
				.tileColour(VOID),
			attack("Slam", Prayer.NONE, "After the cracks he says \"Unworthy...\" and blasts two tiles round him.",
				"Move two tiles away from him before it goes off.")
				.anim(AnimationID.NPC_OCELLUS_PHASE1_EXPLODE)
				.impact(SpotanimID.VFX_OCELLUS_P1_EXPLODE_FLOOR),
			attack("Energy blast", Prayer.NONE, "At two thirds and a quarter he fires the energy he gathered at everyone.",
				"Block his cracks in the middle; the fewer he gets, the fewer shots.")
				.anim(AnimationID.NPC_OCELLUS_PHASE1_EXPEND)
				.proj(SpotanimID.OCELLUS_PROJ_TEST)
				.impact(SpotanimID.VFX_HUMAN_OCELLUS_VOIDFLARE_HEAL)
				.release(2));
	}

	static Boss ocellusPhase2()
	{
		// The portals fire across the room, not from him; the line is drawn from him here.
		return new Boss("Ocellus: phase 2", NpcID.TFA_OCELLUS_P2, AnimationID.NPC_OCELLUS_PHASE2_IDLE,
			attack("Portal lines", Prayer.NONE, "Purple portals fire lines across your quarter; two orange gaps mark the safe spot.",
				"Stand where the rows of the two orange portals cross.")
				.proj(SpotanimID.VFX_OCELLUS_PORTAL_PROJECTILE)
				.tiles(new int[]{-2, 1}, new int[]{-1, 1}, new int[]{1, 1}, new int[]{2, 1},
					new int[]{-2, -1}, new int[]{-1, -1}, new int[]{1, -1}, new int[]{2, -1})
				.tileColour(VOID),
			attack("Next quadrant", Prayer.NONE, "After five volleys pools appear and every portal fires at once.",
				"Step into the orange portal to move to the next quarter.")
				.impact(SpotanimID.VFX_OCELLUS_P2_SAFE_PORTAL_SPAWN));
	}

	static Boss ocellusPhase3()
	{
		return new Boss("Ocellus: phase 3", NpcID.TFA_OCELLUS_P3, AnimationID.NPC_OCELLUS_PHASE3_IDLE,
			attack("Melee", Prayer.MELEE, "He chases his tank and hits everyone next to him.",
				"Pray Melee; non-tanks stand directly opposite the tank for bonus damage.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_BASIC),
			attack("Slash", Prayer.NONE, "Every third swing sweeps a line of void across the floor.",
				"Have him face diagonally so one step takes you out of it.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_SLASH)
				.impact(SpotanimID.VFX_OCELLUS_P3_SHADOW_SLASH_SPOTANIM01)
				.tiles(new int[]{0, 0}, new int[]{0, -1}, new int[]{0, -2}, new int[]{0, -3})
				.tileColour(VOID),
			// Unconfirmed: check in game. The shot's projectile and impact are picked by name.
			attack("Void shot", Prayer.NONE, "If his tank isn't next to him, he fires at the whole team.",
				"Tank him up close so he keeps swinging instead.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_BASIC_PROJECTILE_ALL)
				.proj(SpotanimID.VFX_OCELLUS_MAGIC_PROJANIM01)
				.impact(SpotanimID.VFX_OCELLUS_MAGIC_PROJANIM_IMPACT01)
				.release(2),
			// Unconfirmed: check in game. The falling rubble's graphic is picked by name.
			attack("Void Spin", Prayer.MELEE, "He spins, a sawblade forms under him, and rubble falls on everyone.",
				"Pray Melee, flick it off at the purple pulse, back on as the blade forms.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_PRAYER_IN)
				.impact(SpotanimID.VFX_OCELLUS_FALLING_DEBRIS)
				.release(3),
			attack("Untether", Prayer.MAGIC, "He floats up, casts magic and fills the floor with pink pools.",
				"Pray Magic, keep off the pools, and wait under him.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_UNLEASH_IN)
				.impact(SpotanimID.VFX_OCELLUS_MAGIC_PROJANIM_IMPACT01)
				.release(4),
			attack("Untether slam", Prayer.NONE, "The floor erupts outside him, then he slams down under himself.",
				"Stand under him, then step out on the last glow of the border.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_UNLEASH_OUT),
			attack("Insolence", Prayer.NONE, "Three heavy sweeps, each at a random player, leave cracks behind.",
				"Non-tanks stack on one tile, and run under him between sweeps.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_SUPERIOR_SLASH)
				.impact(SpotanimID.VFX_OCELLUS_P3_SHADOW_SLASH_SUPERIOR_SPOTANIM01)
				.tiles(new int[]{0, 0}, new int[]{0, -1}, new int[]{0, -2}, new int[]{0, -3})
				.tileColour(VOID),
			attack("Void vine", Prayer.NONE, "After a Void Spin he can root a player in a vine that hurts over time.",
				"A teammate attacks the vine to free them.")
				.impact(SpotanimID.VFX_OCELLUS_SPELL_ENTANGLE01_START),
			attack("Void bombs", Prayer.NONE, "Void pools drop on non-tanks and stay on every quarter.",
				"Stack at the edge of the quarter until they drop, to keep the middle clear.")
				.impact(SpotanimID.VFX_OCELLUS_QUADRANT_BOMB_DROP_01)
				.tiles(new int[]{0, 0})
				.tileColour(VOID),
			attack("Void Rift", Prayer.NONE, "A rift that explodes unless killed; killing it resets your attack timer.",
				"Kill it with ranged; ranged always max hits it.")
				.npc(NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC, AnimationID.VFX_OCELLUS_VOIDFLARE_DEFAULT_IDLE),
			attack("Void Siphon", Prayer.NONE, "A rift that shoots healing at Ocellus.",
				"Stand between it and him to block the heal, and kill it with ranged.")
				.npc(NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL, AnimationID.VFX_OCELLUS_VOIDFLARE_HEAL_IDLE)
				.proj(SpotanimID.VFX_OCELLUS_VOIDFLARE_HEALING_PROJANIM),
			attack("Augmenter", Prayer.NONE, "A blue rift that boosts your stats if you kill it.",
				"Kill it with magic; Earth Surge always max hits it.")
				.npc(NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF, AnimationID.VFX_OCELLUS_VOIDFLARE_BUFF_IDLE),
			attack("Quadrant fall", Prayer.NONE, "At 75%, 50% and 25% he destroys the quarter you're on.",
				"Jump the stepping stones to the next quarter before it falls.")
				.anim(AnimationID.NPC_OCELLUS_QUADRANT_DESTROY_IN));
	}

	static Boss ocellusPhase4()
	{
		return new Boss("Ocellus: phase 4", NpcID.TFA_OCELLUS_P3, AnimationID.NPC_OCELLUS_PHASE3_IDLE,
			attack("Deflect melee", Prayer.NONE, "He floats over a void floor and reflects melee, then takes half your health.",
				"Range him from outside the void.")
				.npc(NpcID.TFA_OCELLUS_P3, AnimationID.NPC_OCELLUS_PHASE3_DEFLECT_LOOP)
				.anim(AnimationID.NPC_OCELLUS_PHASE3_DEFLECT_IN)
				.impact(SpotanimID.VFX_OCELLUS_SOUL_FRAGMENT_PLAYER_IDLE)
				.release(3),
			attack("Deflect range", Prayer.NONE, "Then the void covers everything but the ring round him and he reflects ranged.",
				"Melee him from the tiles next to him.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_SOUL_FRAGMENT_START)
				.impact(SpotanimID.VFX_OCELLUS_SOUL_FRAGMENT_PLAYER_IDLE),
			attack("Void chain", Prayer.NONE, "A chain spins over you and crashes on your tile every two ticks.",
				"Step one tile each time it circles; dodging speeds up your next attack.")
				.impact(SpotanimID.VFX_VOID_CHAIN_EXPLOSION)
				.tiles(new int[]{0, 0})
				.tileColour(VOID),
			attack("Soul orb", Prayer.NONE, "The health he took sits in an orb only you can see.",
				"Walk over it once it's full size, or he heals with it.")
				.impact(SpotanimID.VFX_OCELLUS_SOUL_FRAGMENT_PLAYER_REGAIN),
			// The pattern under him gives the style; it's drawn on him, so it isn't shown here.
			attack("Blast melee", Prayer.MELEE, "A void blast; blades forming from the outside mean melee.",
				"Pray Melee before it lands, or it hits hard and heals him.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_HYBRID),
			attack("Blast magic", Prayer.MAGIC, "A large pulsing circle with small rays means magic.",
				"Pray Magic before it lands, or it hits hard and heals him.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_HYBRID),
			attack("Blast ranged", Prayer.RANGED, "Arrows pointing out from him, forming clockwise, mean ranged.",
				"Pray Missiles before it lands, or it hits hard and heals him.")
				.anim(AnimationID.NPC_OCELLUS_PHASE3_MELEE_HYBRID));
	}
}
