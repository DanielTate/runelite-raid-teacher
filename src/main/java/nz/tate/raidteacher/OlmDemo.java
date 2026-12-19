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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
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
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.VarbitID;

/**
 * Plays one Olm attack or hand state near the player, in the game's own colours. Everything is
 * drawn on this client only. All methods must be called on the client thread.
 */
@Singleton
class OlmDemo
{
	enum Demo
	{
		MAGIC_ORB("Magic orb", "The standard magic attack"),
		RANGED_CRYSTAL("Range crystal", "The standard ranged attack"),
		MAGIC_SPHERE("Magic sphere", "The purple sphere: pray magic"),
		RANGED_SPHERE("Range sphere", "The green sphere: pray ranged"),
		MELEE_SPHERE("Melee sphere", "The red sphere: pray melee"),
		FIRE_WALL("Fire wall", "Two lines of fire, one either side of you"),
		ACID_SPRAY("Acid spray", "Acid pools land around you"),
		ACID_DRIP("Acid drip", "Walk around: you leave acid pools behind you"),
		BURN_WITH_ME("Burn with me", "The Deep Burn fireball, then the burn on you"),
		CRYSTAL_BOMB("Crystal bomb", "Two bombs land nearby, then explode"),
		FALLING_CRYSTALS("Roof crystals", "Crystals fall from the roof around you"),
		LIFE_SIPHON("Life siphon", "Two safe spots to stand on while Olm siphons"),

		HAND_CRIPPLED("Crippled", "The melee hand clenches, goes limp, then recovers"),
		HAND_CRYSTALS("Crystals", "The crystal symbol on the hand, then crystals burst under you"),
		HAND_LIGHTNING("Lightning", "The lightning symbol on the hand, then lightning crosses the floor"),
		HAND_PORTALS("Portals", "The ring symbol on the hand, then the swap portals"),
		HAND_HEAL("Heal", "The infinity symbol on the hand while it heals from damage");

		@Getter
		private final String label;
		@Getter
		private final String hint;

		Demo(String label, String hint)
		{
			this.label = label;
			this.hint = hint;
		}
	}

	/**
	 * Scenery and floor effects. RuneLite can't look up the model behind an object or a spotanim,
	 * so the model, animation and colour swaps are copied from the game's own definitions.
	 */
	private enum Effect
	{
		HAND(-1, 1f, 64, 768, 32526, 32525),
		ACID_POOL(-1, 1f, 64, 768, 29311),
		SMALL_CRYSTALS(-1, 1f, 64, 768, 32708),
		LARGE_CRYSTALS(-1, 0.5f, 64, 768, 32502),
		CRYSTAL(-1, 1f, 64, 850, 32690),
		CRYSTAL_SHATTER(AnimationID.OLM_CRYSTAL_EXPLODE, 1f, 64, 850, 19393),
		BOMB_EXPLODE(5422, 0.75f, 84, 850, 20727),
		LIGHTNING(AnimationID.OLM_SHOCKWAVE, 1f, 64, 850, 32693),
		FLAME(6646, 1f, 64, 850, 26584),
		PORTAL(1055, 1f, 124, 910, 2318),
		SIPHON(5835, 1f, 64, 850, 22769);

		private final int animation;
		private final float scale;
		private final int ambient;
		private final int contrast;
		private final int[] models;

		Effect(int animation, float scale, int ambient, int contrast, int... models)
		{
			this.animation = animation;
			this.scale = scale;
			this.ambient = ambient;
			this.contrast = contrast;
			this.models = models;
		}
	}

	private static final Map<Effect, int[][]> RECOLOURS = Map.of(
		Effect.ACID_POOL, new int[][]{{0x0bb3, 0x4ea9}, {0x2342, 0x5139}},
		Effect.SMALL_CRYSTALS, new int[][]{{0x83d8, 0x3bc0}, {0x83c0, 0x3f23}, {0x73c0, 0x3ab5}},
		Effect.CRYSTAL_SHATTER, new int[][]{{0x17c0, 0x5ab9}, {0x2bc0, 0x5ab9}},
		Effect.BOMB_EXPLODE, new int[][]{{0x17bb, 0x56ad}, {0x2829, 0x5d96}, {0x2825, 0x5d96},
			{0x28a1, 0x5b12}, {0x289c, 0x5a96}},
		Effect.PORTAL, new int[][]{{0x2bd2, 0x94e3}}
	);

	/** Cycles are the client's 20ms steps; a game tick is 30 of them. */
	private static final int CYCLES_PER_TICK = 30;
	private static final int TRAVEL_CYCLES = 90;
	private static final int TRAVEL_TICKS = TRAVEL_CYCLES / CYCLES_PER_TICK;
	private static final int FALL_CYCLES = 60;
	private static final int FALL_HEIGHT = 1000;

	/** How far north of the player attacks come from. The hand model faces south. */
	private static final int HAND_DISTANCE = 7;

	private static final int SPOTANIM_KEY = 0x01A0;

	private static final class Falling
	{
		private final RuneLiteObject object;
		private final int floor;
		private final int landCycle;

		private Falling(RuneLiteObject object, int floor, int landCycle)
		{
			this.object = object;
			this.floor = floor;
			this.landCycle = landCycle;
		}
	}

	private final Client client;

	private final Map<RuneLiteObject, Effect> objects = new IdentityHashMap<>();
	private final List<Projectile> projectiles = new ArrayList<>();
	private final List<Falling> falling = new ArrayList<>();
	private final TreeMap<Integer, List<Runnable>> steps = new TreeMap<>();

	private WorldPoint origin;
	private int tick;
	// Where the room puts Olm's melee hand and head; null places them north of the player.
	private WorldPoint handAt;
	private WorldPoint headAt;

	/** True while a demo is on screen, so the vision impaired colours and outlines can stay off. */
	@Getter
	private boolean running;

	@Inject
	OlmDemo(Client client)
	{
		this.client = client;
	}

	/** Lines the routines up with the room's props: the hand animates there, shots leave the head. */
	void setAnchors(WorldPoint hand, WorldPoint head)
	{
		handAt = hand;
		headAt = head;
	}

	/** Plays a routine around {@code at}: where the viewer stood when the room was laid out. */
	void play(Demo demo, WorldPoint at)
	{
		stop();
		Player me = client.getLocalPlayer();
		if (client.getGameState() != GameState.LOGGED_IN || me == null)
		{
			return;
		}
		if (client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1)
		{
			say("Olm demos are turned off inside a raid.");
			return;
		}
		running = true;
		tick = 0;
		origin = at != null ? at : me.getWorldLocation();
		schedule(demo);
	}

	void stop()
	{
		objects.keySet().forEach(o -> o.setActive(false));
		objects.clear();
		falling.clear();
		projectiles.forEach(p -> p.setEndCycle(0));
		projectiles.clear();
		steps.clear();
		Player me = client.getLocalPlayer();
		if (running && me != null)
		{
			me.removeSpotAnim(SPOTANIM_KEY);
		}
		running = false;
	}

	void onGameTick()
	{
		if (!running)
		{
			return;
		}
		tick++;
		while (running && !steps.isEmpty() && steps.firstKey() <= tick)
		{
			steps.pollFirstEntry().getValue().forEach(Runnable::run);
		}
	}

	/** Moves falling crystals; called every client cycle so the drop is smooth. */
	void onClientTick()
	{
		int cycle = client.getGameCycle();
		for (Iterator<Falling> it = falling.iterator(); it.hasNext(); )
		{
			Falling f = it.next();
			int left = f.landCycle - cycle;
			if (left > 0)
			{
				f.object.setZ(f.floor - FALL_HEIGHT * left / FALL_CYCLES);
				continue;
			}
			it.remove();
			LocalPoint where = f.object.getLocation();
			f.object.setActive(false);
			place(Effect.CRYSTAL_SHATTER, where, false);
		}
	}

	private void schedule(Demo demo)
	{
		switch (demo)
		{
			case MAGIC_ORB:
				attack(SpotanimID.OLM_FIREBREATH_TRAVEL, -1);
				break;
			case RANGED_CRYSTAL:
				attack(SpotanimID.OLM_GENERIC_RANGE_PROJ, -1);
				break;
			case MAGIC_SPHERE:
				attack(SpotanimID.OLM_WEAK_MAGE_PROJ, SpotanimID.OLM_WEAK_MAGE_IMPACT);
				break;
			case RANGED_SPHERE:
				attack(SpotanimID.OLM_WEAK_RANGE_PROJ, SpotanimID.OLM_WEAK_RANGE_IMPACT);
				break;
			case MELEE_SPHERE:
				attack(SpotanimID.OLM_WEAK_MELEE_PROJ, SpotanimID.OLM_WEAK_MELEE_IMPACT);
				break;
			case FIRE_WALL:
				fireWall();
				break;
			case ACID_SPRAY:
				acidSpray();
				break;
			case ACID_DRIP:
				for (int i = 0; i < 15; i++)
				{
					at(i, () ->
					{
						Player me = client.getLocalPlayer();
						if (me != null)
						{
							place(Effect.ACID_POOL, me.getWorldLocation(), true);
						}
					});
				}
				at(22, this::stop);
				break;
			case BURN_WITH_ME:
				burnWithMe();
				break;
			case CRYSTAL_BOMB:
				crystalBombs();
				break;
			case FALLING_CRYSTALS:
				fallingCrystals();
				break;
			case LIFE_SIPHON:
				lifeSiphon();
				break;
			case HAND_CRIPPLED:
				hand(AnimationID.OLM_HAND_LEFT_IDLE, AnimationID.OLM_HAND_LEFT_STUNNED,
					AnimationID.OLM_HAND_LEFT_STUNNED_IDLE, AnimationID.OLM_HAND_LEFT_STUNNED_IDLE,
					AnimationID.OLM_HAND_LEFT_STUNNED_IDLE, AnimationID.OLM_HAND_LEFT_STUNNED_IDLE,
					AnimationID.OLM_HAND_LEFT_UNSTUNNED, AnimationID.OLM_HAND_LEFT_IDLE);
				at(18, this::stop);
				break;
			case HAND_CRYSTALS:
				cast(AnimationID.OLM_HAND_LEFT_CAST_STUN);
				at(3, () -> place(Effect.SMALL_CRYSTALS, origin, true));
				at(6, () ->
				{
					remove(Effect.SMALL_CRYSTALS);
					place(Effect.LARGE_CRYSTALS, origin, true);
				});
				at(10, this::stop);
				break;
			case HAND_LIGHTNING:
				cast(AnimationID.OLM_HAND_LEFT_CAST_EARTHSHOCK);
				lightning();
				break;
			case HAND_PORTALS:
				cast(AnimationID.OLM_HAND_LEFT_CAST_EARTHQUAKE);
				portals();
				break;
			case HAND_HEAL:
				hand(AnimationID.OLM_HAND_LEFT_IDLE, AnimationID.OLM_HAND_LEFT_CAST_HEAL,
					AnimationID.OLM_HAND_LEFT_CAST_HEAL, AnimationID.OLM_HAND_LEFT_CAST_HEAL,
					AnimationID.OLM_HAND_LEFT_IDLE);
				at(11, this::stop);
				break;
		}
	}

	private void attack(int projectile, int impact)
	{
		shoot(projectile, origin, true);
		if (impact != -1)
		{
			at(TRAVEL_TICKS, () -> onPlayer(impact));
		}
		at(TRAVEL_TICKS + 2, this::stop);
	}

	private void fireWall()
	{
		// The walls run from Olm's wall out into the room (north to south here, with Olm north),
		// one either side of the player.
		int halfLength = 4;
		// Right next to the player: they stand in a one-tile lane between the walls.
		int gap = 1;
		for (int side : new int[]{-gap, gap})
		{
			shoot(SpotanimID.OLM_FIREWALL_TRAVEL, origin.dx(side).dy(halfLength), false);
			for (int y = -halfLength; y <= halfLength; y++)
			{
				WorldPoint tile = origin.dx(side).dy(y);
				at(TRAVEL_TICKS, () -> place(Effect.FLAME, tile, true));
			}
		}
		at(TRAVEL_TICKS + 12, this::stop);
	}

	private void acidSpray()
	{
		int[][] pools = {{-3, 1}, {-1, -2}, {0, 2}, {1, 0}, {2, -3}, {3, 2}, {-2, 3}, {-3, -3}};
		for (int[] pool : pools)
		{
			WorldPoint tile = origin.dx(pool[0]).dy(pool[1]);
			shoot(SpotanimID.OLM_ACID_SPIT, tile, false);
			at(TRAVEL_TICKS, () -> place(Effect.ACID_POOL, tile, true));
		}
		at(TRAVEL_TICKS + 10, this::stop);
	}

	private void burnWithMe()
	{
		shoot(SpotanimID.OLM_BURNWITHME_TRAVEL, origin, true);
		for (int i = 0; i < 3; i++)
		{
			at(TRAVEL_TICKS + i * 4, () ->
			{
				onPlayer(SpotanimID.OLM_BURNWITHME_PL_SPOT);
				Player me = client.getLocalPlayer();
				if (me != null)
				{
					me.setOverheadText("Burn with me!");
					me.setOverheadCycle(3 * CYCLES_PER_TICK);
				}
			});
		}
		at(TRAVEL_TICKS + 12, this::stop);
	}

	private void crystalBombs()
	{
		for (WorldPoint tile : new WorldPoint[]{origin.dx(-3).dy(1), origin.dx(3).dy(-1)})
		{
			shoot(SpotanimID.OLM_CRYSTAL_BOMB_TRAVEL, tile, false);
			at(TRAVEL_TICKS, () -> place(Effect.CRYSTAL, tile, true));
			at(TRAVEL_TICKS + 6, () -> place(Effect.BOMB_EXPLODE, tile, false));
		}
		at(TRAVEL_TICKS + 7, () -> remove(Effect.CRYSTAL));
		at(TRAVEL_TICKS + 11, this::stop);
	}

	private void fallingCrystals()
	{
		int[][] drops = {{0, 2}, {-2, 0}, {2, 1}, {-1, -2}, {3, -1}, {-3, 2}, {1, -3}, {0, 0}};
		for (int i = 0; i < drops.length; i++)
		{
			WorldPoint tile = origin.dx(drops[i][0]).dy(drops[i][1]);
			at(i, () -> drop(tile));
		}
		at(drops.length + 4, this::stop);
	}

	private void lifeSiphon()
	{
		for (WorldPoint tile : new WorldPoint[]{origin.dx(-3).dy(-1), origin.dx(3).dy(1)})
		{
			shoot(SpotanimID.OLM_HEALME_SPIT, tile, false);
			at(TRAVEL_TICKS, () -> place(Effect.SIPHON, tile, true));
		}
		at(TRAVEL_TICKS + 10, this::stop);
	}

	private void lightning()
	{
		// Bolts run along the chamber, parallel to Olm's wall (east to west here, with Olm north).
		int reach = 6;
		for (int y : new int[]{-2, 0, 2})
		{
			// Neighbouring bolts run in opposite directions.
			int direction = y == 0 ? 1 : -1;
			for (int i = 0; i <= reach * 2; i++)
			{
				WorldPoint tile = origin.dx(direction * (i - reach)).dy(y);
				at(3 + i, () -> place(Effect.LIGHTNING, tile, false));
			}
		}
		at(3 + reach * 2 + 2, this::stop);
	}

	private void portals()
	{
		WorldPoint other = origin.dx(3).dy(-2);
		for (int t = 3; t <= 9; t += 2)
		{
			at(t, () ->
			{
				onPlayer(SpotanimID.OLM_PLAYERSWAP_0);
				place(Effect.PORTAL, other, false);
			});
		}
		at(12, this::stop);
	}

	private void cast(int animation)
	{
		hand(AnimationID.OLM_HAND_LEFT_IDLE, animation, AnimationID.OLM_HAND_LEFT_IDLE);
	}

	/** Shows the melee hand playing each animation in turn, then repeating the last one. */
	private void hand(int... animations)
	{
		RuneLiteObject hand = place(Effect.HAND, handAt != null ? handAt : origin.dy(HAND_DISTANCE), true);
		if (hand == null)
		{
			return;
		}
		Queue<Integer> next = new ArrayDeque<>();
		for (int animation : animations)
		{
			next.add(animation);
		}
		AnimationController controller = new AnimationController(client, next.remove());
		controller.setOnFinished(c ->
		{
			if (next.isEmpty())
			{
				c.loop();
			}
			else
			{
				c.setAnimation(client.loadAnimation(next.remove()));
			}
		});
		hand.setAnimationController(controller);
		// The model covers 5 by 8 tiles, so it needs sorting against more than its own tile.
		hand.setRadius(320);
		hand.setDrawFrontTilesFirst(true);
	}

	private void at(int ticks, Runnable step)
	{
		steps.computeIfAbsent(ticks, t -> new ArrayList<>()).add(step);
	}

	private void shoot(int spotanim, WorldPoint target, boolean followPlayer)
	{
		int cycle = client.getGameCycle();
		// From the front of the head (2 tiles south of its middle) when the room is shown.
		WorldPoint from = headAt != null ? headAt.dy(-2) : origin.dy(HAND_DISTANCE - 1);
		Projectile projectile = client.createProjectile(spotanim, from, 100, null,
			target, followPlayer ? 60 : 0, followPlayer ? client.getLocalPlayer() : null,
			cycle, cycle + TRAVEL_CYCLES, 16, 64);
		client.getProjectiles().addLast(projectile);
		projectiles.add(projectile);
	}

	private void onPlayer(int spotanim)
	{
		Player me = client.getLocalPlayer();
		if (me != null)
		{
			me.createSpotAnim(SPOTANIM_KEY, spotanim, 0, 0);
		}
	}

	private void drop(WorldPoint tile)
	{
		RuneLiteObject object = place(Effect.CRYSTAL, tile, true);
		if (object != null)
		{
			int floor = object.getZ();
			object.setZ(floor - FALL_HEIGHT);
			falling.add(new Falling(object, floor, client.getGameCycle() + FALL_CYCLES));
		}
	}

	private RuneLiteObject place(Effect effect, WorldPoint tile, boolean loop)
	{
		LocalPoint where = LocalPoint.fromWorld(client.getTopLevelWorldView(), tile);
		return where == null ? null : place(effect, where, loop);
	}

	private RuneLiteObject place(Effect effect, LocalPoint where, boolean loop)
	{
		Model model = model(effect);
		if (model == null)
		{
			return null;
		}
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(model);
		if (effect.animation != -1)
		{
			object.setAnimation(client.loadAnimation(effect.animation));
			object.setShouldLoop(loop);
		}
		object.setLocation(where, client.getTopLevelWorldView().getPlane());
		object.setActive(true);
		objects.put(object, effect);
		return object;
	}

	private void remove(Effect effect)
	{
		objects.forEach((object, kind) ->
		{
			if (kind == effect)
			{
				object.setActive(false);
			}
		});
	}

	private Model model(Effect effect)
	{
		ModelData[] parts = new ModelData[effect.models.length];
		for (int i = 0; i < parts.length; i++)
		{
			parts[i] = client.loadModelData(effect.models[i]);
			if (parts[i] == null)
			{
				return null;
			}
		}
		// Copy before changing anything: the loaded data is shared with the rest of the game.
		ModelData data = (parts.length == 1 ? parts[0] : client.mergeModels(parts))
			.shallowCopy().cloneColors().cloneVertices();
		for (int[] swap : RECOLOURS.getOrDefault(effect, new int[0][]))
		{
			data.recolor((short) swap[0], (short) swap[1]);
		}
		if (effect.scale != 1f)
		{
			int size = Math.round(128 * effect.scale);
			data.scale(size, size, size);
		}
		return data.light(effect.ambient, effect.contrast, ModelData.DEFAULT_X, ModelData.DEFAULT_Y, ModelData.DEFAULT_Z);
	}

	private void say(String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", message, null);
	}
}
