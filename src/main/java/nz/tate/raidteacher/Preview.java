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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.AnimationController;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Model;
import net.runelite.api.ModelData;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarbitID;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prop;
import nz.tate.raidteacher.Catalogue.Role;
import nz.tate.raidteacher.Catalogue.Room;

/**
 * Plays attacks: the boss's own model appears north of the viewer, does the attack and fires
 * its projectile at them. Drawn on this client only. Call everything on the client thread.
 */
@Singleton
class Preview
{
	/** Cycles are the client's 20ms steps; a game tick is 30 of them. */
	private static final int CYCLES_PER_TICK = 30;
	// Tiles between the viewer and the nearest edge of the boss.
	private static final int GAP = 4;
	// Ticks between attacks when playing a boss's whole list.
	private static final int BETWEEN = 4;
	private static final int SPOTANIM_KEY = 0x01A1;

	private final Client client;
	private final OlmDemo olmDemo;

	private final TreeMap<Integer, List<Runnable>> steps = new TreeMap<>();
	private final List<Projectile> projectiles = new ArrayList<>();
	private final Deque<Attack> queue = new ArrayDeque<>();
	@Getter
	private volatile RuneLiteObject model;
	@Getter
	private volatile LocalPoint modelLocation;
	private int modelNpc = -1;
	private Boss boss;
	private WorldPoint origin;
	private int tick;

	/** The attack on screen, for the caption; null when nothing is playing. */
	@Getter
	private volatile Attack current;
	@Getter
	private volatile Boss currentBoss;
	/** The boss left standing between attacks; null when none is spawned. */
	@Getter
	private volatile Boss spawned;
	/** The room drawn around the viewer, and its south-west tile; null when none is shown. */
	@Getter
	private volatile Room room;
	@Getter
	private volatile WorldPoint roomCorner;
	/** The tiles the attack playing now lands on, and their colour. */
	@Getter
	private volatile List<WorldPoint> marked = List.of();
	@Getter
	private volatile Color markedColour;
	/** The room's props on screen, with where each stands, for the grey-out to leave clear. */
	@Getter
	private volatile List<Placed> props = List.of();
	/** The attack played most recently, kept after it ends, for reporting a problem with it. */
	@Getter
	private volatile Attack lastAttack;
	@Getter
	private volatile Boss lastBoss;
	/** Told when {@link #spawned} changes. Runs on the client thread. */
	private Runnable onSpawnChanged = () -> { };

	@Inject
	Preview(Client client, OlmDemo olmDemo)
	{
		this.client = client;
		this.olmDemo = olmDemo;
	}

	void setOnSpawnChanged(Runnable onSpawnChanged)
	{
		this.onSpawnChanged = onSpawnChanged;
	}

	/** Plays the attacks one after another (one attack, or a boss's whole list). */
	void play(Boss boss, List<Attack> attacks)
	{
		if (spawned != null && spawned != boss)
		{
			despawn();
		}
		stop();
		if (attacks.isEmpty() || !canShow())
		{
			return;
		}
		this.boss = boss;
		if (spawned == null)
		{
			origin = client.getLocalPlayer().getWorldLocation();
			showRoom(boss);
		}
		queue.addAll(attacks);
		tick = 0;
		next();
	}

	/** Leaves the boss standing, idle, until it's despawned. Its attacks then play from it. */
	void spawn(Boss boss)
	{
		despawn();
		if (!canShow())
		{
			return;
		}
		origin = client.getLocalPlayer().getWorldLocation();
		spawned = boss;
		showRoom(boss);
		standIdle();
		onSpawnChanged.run();
	}

	void despawn()
	{
		boolean was = spawned != null;
		spawned = null;
		stop();
		if (was)
		{
			onSpawnChanged.run();
		}
	}

	/** Stops any attacks. A spawned boss stays, back on its idle. */
	void stop()
	{
		queue.clear();
		steps.clear();
		if (spawned != null)
		{
			clearEffects();
			standIdle();
		}
		else
		{
			clearScene();
		}
		boss = null;
		current = null;
		currentBoss = null;
		marked = List.of();
		showOlmHand(true);
		if (spawned == null)
		{
			showRoom(null);
		}
	}

	/** A boss is on screen: spawned, or playing an attack. */
	boolean isShowing()
	{
		return spawned != null || current != null;
	}

	/** Lays the boss's room out so the viewer stands on its viewer tile, with its props. */
	private void showRoom(Boss boss)
	{
		Room r = boss == null ? null : boss.room;
		if (r == room && r != null)
		{
			return;
		}
		props.forEach(p -> p.object.setActive(false));
		props = List.of();
		roomCorner = r == null ? null : origin.dx(-r.viewerX).dy(-r.viewerY);
		room = r;
		WorldPoint hand = null;
		WorldPoint head = null;
		if (r != null)
		{
			List<Placed> placed = new ArrayList<>();
			for (Prop prop : r.props)
			{
				WorldPoint tile = roomCorner.dx(prop.x).dy(prop.y);
				Placed p = place(prop, tile);
				if (p != null)
				{
					placed.add(p);
				}
				hand = prop.role == Role.OLM_HAND ? tile : hand;
				head = prop.role == Role.OLM_HEAD ? tile : head;
			}
			props = placed;
		}
		olmDemo.setAnchors(hand, head);
	}

	/** Olm is drawn by his room's head and claw props, not his NPC model. */
	private static boolean drawnByProps(Boss boss)
	{
		if (boss.room != null)
		{
			for (Prop prop : boss.room.props)
			{
				if (prop.role == Role.OLM_HEAD)
				{
					return true;
				}
			}
		}
		return false;
	}

	/** Shows or hides the prop Olm's routines animate themselves (his melee hand). */
	private void showOlmHand(boolean show)
	{
		for (Placed p : props)
		{
			if (p.prop.role == Role.OLM_HAND)
			{
				p.object.setActive(show);
			}
		}
	}

	private Placed place(Prop prop, WorldPoint tile)
	{
		WorldView view = client.getTopLevelWorldView();
		LocalPoint at = LocalPoint.fromWorld(view, tile);
		ModelData[] parts = new ModelData[prop.models.length];
		for (int i = 0; i < parts.length; i++)
		{
			parts[i] = client.loadModelData(prop.models[i]);
			if (parts[i] == null || at == null)
			{
				return null;
			}
		}
		Model built = (parts.length == 1 ? parts[0] : client.mergeModels(parts))
			.light(64, 768, ModelData.DEFAULT_X, ModelData.DEFAULT_Y, ModelData.DEFAULT_Z);
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(built);
		object.setLocation(at, view.getPlane());
		object.setOrientation(0);
		// Olm's pieces cover 5 by 8 tiles, so they need sorting against more than their own tile.
		object.setRadius(320);
		object.setDrawFrontTilesFirst(true);
		if (prop.animation != -1)
		{
			AnimationController controller = new AnimationController(client, prop.animation);
			controller.setOnFinished(AnimationController::loop);
			object.setAnimationController(controller);
		}
		object.setActive(true);
		return new Placed(prop, object, at);
	}

	/** A prop on screen. */
	static final class Placed
	{
		final Prop prop;
		final RuneLiteObject object;
		final LocalPoint at;

		Placed(Prop prop, RuneLiteObject object, LocalPoint at)
		{
			this.prop = prop;
			this.object = object;
			this.at = at;
		}
	}

	private boolean canShow()
	{
		if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
		{
			return false;
		}
		if (inRaid())
		{
			say("Raid Teacher previews are turned off inside a raid.");
			return false;
		}
		return true;
	}

	private void standIdle()
	{
		if (drawnByProps(spawned))
		{
			return;
		}
		place(spawned.npc);
		if (model != null && spawned.idle != -1)
		{
			animate(model, spawned.idle, spawned.idle);
		}
	}

	boolean isRunning()
	{
		return current != null;
	}

	void onGameTick()
	{
		olmDemo.onGameTick();
		if (current == null)
		{
			return;
		}
		tick++;
		while (current != null && !steps.isEmpty() && steps.firstKey() <= tick)
		{
			steps.pollFirstEntry().getValue().forEach(Runnable::run);
		}
		// Olm's routines run for their own length: move on once the routine has finished.
		if (current != null && current.olm != null && !olmDemo.isRunning() && steps.isEmpty())
		{
			at(tick + BETWEEN, this::next);
		}
	}

	void onClientTick()
	{
		olmDemo.onClientTick();
	}

	/** Inside CoX, ToB or ToA, where previews are never shown. */
	boolean inRaid()
	{
		WorldView view = client.getTopLevelWorldView();
		boolean instance = view != null && view.isInstance();
		return client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1
			|| client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS) > 1
			|| instance && client.getVarbitValue(VarbitID.TOA_CLIENT_PARTYSTATUS) > 0
			|| instance && tfaNearby(view);
	}

	/**
	 * The Fractured Archive has no "in the raid" flag, so it's spotted by its own NPCs in an
	 * instance.
	 */
	private static boolean tfaNearby(WorldView view)
	{
		for (NPC npc : view.npcs())
		{
			if (TFA_NPCS.contains(npc.getId()))
			{
				return true;
			}
		}
		return false;
	}

	// Every NPC whose game name starts TFA_ (runelite-api 1.13.9).
	private static final Set<Integer> TFA_NPCS = Set.of(
		NpcID.TFA_BORK, NpcID.TFA_SMORK, NpcID.TFA_BORK_SMORK_HP_UI_HANDLER, NpcID.TFA_DAGONHAI_LEADER,
		NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED, NpcID.TFA_DAGONHAI_MINION_1,
		NpcID.TFA_DAGONHAI_MINION_1_UNSHIELDED, NpcID.TFA_DAGONHAI_MINION_2,
		NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED, NpcID.TFA_DAGONHAI_FOCUS, NpcID.TFA_DAGONHAI_DEMON,
		NpcID.TFA_DAGONHAI_RIFT, NpcID.TFA_EZEKIEL, NpcID.TFA_EZEKIEL_SWORD,
		NpcID.TFA_EZEKIEL_SWORD_NOOP, NpcID.TFA_EZEKIEL_FINALE_VFX, NpcID.TFA_EZEKIEL_DEATH_SWORD,
		NpcID.TFA_GUARDIAN_START, NpcID.TFA_GUARDIAN_DEAD, NpcID.TFA_GUARDIAN,
		NpcID.TFA_GUARDIAN_UNSHIELDED, NpcID.TFA_GUARDIAN_BATTERY_INACTIVE,
		NpcID.TFA_GUARDIAN_BATTERY_ACTIVE, NpcID.TFA_GUARDIAN_BATTERY_DESTROYED, NpcID.TFA_JELLY_BOSS,
		NpcID.TFA_JELLY_MINION, NpcID.TFA_MOIA, NpcID.TFA_INVISIBLE_NPC, NpcID.TFA_INVISIBLE_NPC_2X2,
		NpcID.TFA_MOIA_MINION, NpcID.TFA_OCELLUS_INTRO, NpcID.TFA_OCELLUS_INTRO_NOT_MET,
		NpcID.TFA_OCELLUS_INTRO_MET, NpcID.TFA_OCELLUS_P1, NpcID.TFA_OCELLUS_P2,
		NpcID.TFA_OCELLUS_P2_SWORD_HITBOX, NpcID.TFA_OCELLUS_P3, NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC,
		NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL, NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF,
		NpcID.TFA_OCELLUS_P3_VOID_VINE, NpcID.TFA_OCELLUS_P3_ANIM_DEBUG, NpcID.TFA_BLADE_NPC_VAULT_ENTRY,
		NpcID.TFA_XARTH, NpcID.TFA_XARTH_RUBBLE_NPC, NpcID.TFA_XARTH_RUBBLE_NPC_DESTROYED,
		NpcID.TFA_XARTH_CORPSE, NpcID.TFA_XARTH_CORPSE_DOUSED, NpcID.TFA_BUTTERFLY01,
		NpcID.TFA_VAULT_EXIT_SMALL, NpcID.TFA_GATHERING_SPRITE, NpcID.TFA_RECORD_KEEPER,
		NpcID.TFA_WIZARD_APPRENTICE, NpcID.TFA_IVY_SOPHISTA, NpcID.TFA_MESSENGER,
		NpcID.TFA_ROOM_NAVIGATOR, NpcID.TFA_ARMACUS_SELLES_ENDING, NpcID.TFA_IVY_SOPHISTA_ENDING,
		NpcID.TFA_EVA_CASHIEN_ENDING, NpcID.TFA_LOBBY_BANKER, NpcID.TFA_IVY_SOPHISTA_NOOP,
		NpcID.TFA_IVY_SOPHISTA_CUTSCENE, NpcID.TFA_UNIQUE_CHEST_VAULT_CLOSED,
		NpcID.TFA_UNIQUE_CHEST_VAULT_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_CLOSED_NOTMINE,
		NpcID.TFA_REWARDS_CHEST_VAULT_CLOSED_MINE, NpcID.TFA_REWARDS_CHEST_VAULT_OPEN_NOTMINE,
		NpcID.TFA_REWARDS_CHEST_VAULT_OPEN_MINE, NpcID.TFA_REWARDS_CHEST_VAULT_1_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_1_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_2_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_2_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_3_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_3_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_4_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_4_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_5_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_5_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_6_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_6_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_7_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_7_OPEN, NpcID.TFA_REWARDS_CHEST_VAULT_8_CLOSED,
		NpcID.TFA_REWARDS_CHEST_VAULT_8_OPEN, NpcID.TFA_MIDRAID_SUPPLIES_NPC,
		NpcID.TFA_MIDRAID_SUPPLIES_NPC_INACTIVE);

	private void next()
	{
		Attack attack = queue.poll();
		if (attack == null)
		{
			// Each attack already ends with a pause, so the caption has been up long enough.
			stop();
			return;
		}
		steps.clear();
		marked = List.of();
		current = attack;
		currentBoss = boss;
		lastAttack = attack;
		lastBoss = boss;
		if (attack.olm != null)
		{
			clearScene();
			// The hand routines draw and animate the melee claw themselves.
			showOlmHand(!attack.olm.name().startsWith("HAND_"));
			olmDemo.play(attack.olm, origin);
			return;
		}
		olmDemo.stop();
		at(tick + playGeneric(attack), this::next);
	}

	/** Shows the attack; returns how many ticks it takes. */
	private int playGeneric(Attack attack)
	{
		int npc = attack.npc != -1 ? attack.npc : boss.npc;
		int idle = attack.npc != -1 ? attack.idle : boss.idle;
		NPCComposition def = client.getNpcDefinition(npc);
		int size = def == null ? 1 : Math.max(1, def.getSize());
		WorldPoint centre = place(npc);
		if (model != null && attack.animation != -1)
		{
			animate(model, attack.animation, idle);
		}
		else if (model != null && idle != -1)
		{
			animate(model, idle, idle);
		}
		int travel = 2;
		if (attack.tiles != null)
		{
			List<WorldPoint> tiles = new ArrayList<>();
			for (int[] offset : attack.tiles)
			{
				tiles.add(origin.dx(offset[0]).dy(offset[1]));
			}
			markedColour = attack.tileColour;
			marked = tiles;
			at(tick + attack.release + travel + 1, () -> marked = List.of());
		}
		if (attack.projectile != -1)
		{
			int height = 60 + 30 * size;
			at(tick + attack.release, () ->
			{
				if (attack.tiles == null)
				{
					shoot(attack.projectile, centre, height, origin, true, travel);
				}
				else
				{
					for (int[] offset : attack.tiles)
					{
						shoot(attack.projectile, centre, height, origin.dx(offset[0]).dy(offset[1]), false, travel);
					}
				}
			});
		}
		if (attack.impact != -1)
		{
			int when = tick + (attack.projectile != -1 ? attack.release + travel : attack.release);
			at(when, () -> onViewer(attack.impact));
		}
		return attack.release + travel + BETWEEN;
	}

	/**
	 * Puts the NPC's model in the boss's spot, unless it's already there, so its near edge is
	 * GAP tiles north of where the viewer stood. Returns the middle tile.
	 */
	private WorldPoint place(int npc)
	{
		NPCComposition def = client.getNpcDefinition(npc);
		int size = def == null ? 1 : Math.max(1, def.getSize());
		Room r = room;
		WorldPoint corner = r != null
			? roomCorner.dx(r.bossX).dy(r.bossY)
			: origin.dx(-(size - 1) / 2).dy(GAP + 1);
		if (model == null || modelNpc != npc)
		{
			clearScene();
			model = create(def, corner, size);
			modelNpc = npc;
		}
		return corner.dx((size - 1) / 2).dy((size - 1) / 2);
	}

	private RuneLiteObject create(NPCComposition def, WorldPoint corner, int size)
	{
		Model built = model(def);
		LocalPoint tile = LocalPoint.fromWorld(client.getTopLevelWorldView(), corner);
		if (built == null || tile == null)
		{
			return null;
		}
		// A big NPC's position is the middle of its footprint.
		LocalPoint middle = new LocalPoint(tile.getX() + (size - 1) * 64, tile.getY() + (size - 1) * 64, tile.getWorldView());
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(built);
		object.setLocation(middle, client.getTopLevelWorldView().getPlane());
		modelLocation = middle;
		// Facing south, towards the viewer.
		object.setOrientation(0);
		object.setRadius(64 * size);
		object.setDrawFrontTilesFirst(true);
		object.setActive(true);
		return object;
	}

	/** The NPC's model as the game builds it: its parts merged, recoloured and scaled. */
	private Model model(NPCComposition def)
	{
		if (def == null || def.getModels() == null)
		{
			return null;
		}
		int[] ids = def.getModels();
		ModelData[] parts = new ModelData[ids.length];
		for (int i = 0; i < ids.length; i++)
		{
			parts[i] = client.loadModelData(ids[i]);
			if (parts[i] == null)
			{
				return null;
			}
		}
		// Copy before changing anything: the loaded data is shared with the rest of the game.
		ModelData data = (parts.length == 1 ? parts[0] : client.mergeModels(parts))
			.shallowCopy().cloneColors().cloneVertices();
		short[] from = def.getColorToReplace();
		short[] to = def.getColorToReplaceWith();
		if (from != null && to != null)
		{
			for (int i = 0; i < Math.min(from.length, to.length); i++)
			{
				data.recolor(from[i], to[i]);
			}
		}
		if (def.getWidthScale() != 128 || def.getHeightScale() != 128)
		{
			data.scale(def.getWidthScale(), def.getHeightScale(), def.getWidthScale());
		}
		return data.light(64, 850, ModelData.DEFAULT_X, ModelData.DEFAULT_Y, ModelData.DEFAULT_Z);
	}

	private void animate(RuneLiteObject object, int animation, int idle)
	{
		AnimationController controller = new AnimationController(client, animation);
		controller.setOnFinished(c ->
		{
			if (idle != -1)
			{
				c.setAnimation(client.loadAnimation(idle));
				c.setOnFinished(AnimationController::loop);
			}
			else if (c.getAnimation() != null)
			{
				// Hold the last frame: a finished animation otherwise drops the model to its
				// unposed shape.
				c.setFrame(c.getAnimation().getNumFrames() - 1);
			}
		});
		object.setAnimationController(controller);
	}

	private void shoot(int spotanim, WorldPoint from, int height, WorldPoint target, boolean atViewer, int ticks)
	{
		int cycle = client.getGameCycle();
		Projectile projectile = client.createProjectile(spotanim, from, height, null, target,
			atViewer ? 60 : 0, atViewer ? client.getLocalPlayer() : null,
			cycle, cycle + ticks * CYCLES_PER_TICK, 16, 64);
		client.getProjectiles().addLast(projectile);
		projectiles.add(projectile);
	}

	private void onViewer(int spotanim)
	{
		Player me = client.getLocalPlayer();
		if (me != null)
		{
			me.createSpotAnim(SPOTANIM_KEY, spotanim, 0, 0);
		}
	}

	private void at(int atTick, Runnable step)
	{
		steps.computeIfAbsent(atTick, t -> new ArrayList<>()).add(step);
	}

	private void clearScene()
	{
		clearEffects();
		if (model != null)
		{
			model.setActive(false);
			model = null;
		}
		modelNpc = -1;
	}

	/** Everything but the boss model: Olm's routine, projectiles and the hit on the viewer. */
	private void clearEffects()
	{
		olmDemo.stop();
		projectiles.forEach(p -> p.setEndCycle(0));
		projectiles.clear();
		Player me = client.getLocalPlayer();
		if (me != null)
		{
			me.removeSpotAnim(SPOTANIM_KEY);
		}
	}

	private void say(String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", message, null);
	}
}
