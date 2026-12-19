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

import com.google.inject.Provides;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Named;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Model;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.Renderable;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.callback.RenderCallback;
import net.runelite.client.callback.RenderCallbackManager;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;

@PluginDescriptor(
	name = "Raid Teacher",
	description = "Learn and teach raid boss attacks: preview any attack from CoX, ToB, ToA or TFA near you, with a caption, so you know what to expect or can show others on stream",
	tags = {"raids", "cox", "tob", "toa", "tfa", "teaching", "learning", "olm", "verzik", "wardens"}
)
public class RaidTeacherPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private RaidTeacherConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private CaptionOverlay captionOverlay;

	@Inject
	private RoomOverlay roomOverlay;

	@Inject
	private OlmOutlineOverlay outlineOverlay;

	@Inject
	private Preview preview;

	@Inject
	private ClientToolbar clientToolbar;

	// Vision impaired mode isn't in a release yet (Dan), so it only runs in developer mode.
	@Inject
	@Named("developerMode")
	private boolean developerMode;

	@Inject
	private RenderCallbackManager renderCallbackManager;

	// Read on every draw of every NPC and player, so kept here rather than asked of the config.
	private volatile boolean greyWorld;

	@Inject
	private ConfigManager configManager;

	private final RenderCallback hideOthers = new RenderCallback()
	{
		@Override
		public boolean addEntity(Renderable renderable, boolean ui)
		{
			return shouldDraw(renderable);
		}
	};

	private RaidTeacherPanel panel;
	private NavigationButton navigationButton;

	// Projectile models share their colour arrays with the client's cached copy, so we keep the
	// originals to put back when vision impaired mode is turned off.
	private final Map<int[], int[]> originals = new IdentityHashMap<>();

	@Provides
	RaidTeacherConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RaidTeacherConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(roomOverlay);
		greyWorld = config.greyWorld();
		renderCallbackManager.register(hideOthers);
		overlayManager.add(captionOverlay);
		if (developerMode)
		{
			overlayManager.add(outlineOverlay);
		}
		panel = injector.getInstance(RaidTeacherPanel.class);
		preview.setOnSpawnChanged(() -> SwingUtilities.invokeLater(() -> panel.showSpawned(preview.getSpawned())));
		navigationButton = NavigationButton.builder()
			.tooltip("Raid Teacher")
			.icon(ImageUtil.loadImageResource(RaidTeacherPlugin.class, "panel_icon.png"))
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navigationButton);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(roomOverlay);
		renderCallbackManager.unregister(hideOthers);
		overlayManager.remove(captionOverlay);
		overlayManager.remove(outlineOverlay);
		clientToolbar.removeNavigation(navigationButton);
		clientThread.invoke(() ->
		{
			restoreAll();
			preview.despawn();
		});
	}

	void play(Boss boss, List<Attack> attacks)
	{
		clientThread.invoke(() ->
		{
			restoreAll();
			preview.play(boss, attacks);
		});
	}

	void stop()
	{
		clientThread.invoke(preview::stop);
	}

	/**
	 * Reports the attack played last: opens GitHub's issue form filled in with its details, or
	 * copies them for pasting.
	 */
	void report(boolean open)
	{
		clientThread.invoke(() ->
		{
			String details = Report.details(panel.getRaids(), preview.getLastBoss(), preview.getLastAttack(),
				preview.getSpawned(), config, configManager);
			String link = Report.link(panel.getRaids(), preview.getLastBoss(), preview.getLastAttack(), details);
			SwingUtilities.invokeLater(() ->
			{
				if (open)
				{
					LinkBrowser.browse(link);
				}
				else
				{
					Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(details), null);
				}
			});
		});
	}

	/** Spawns the boss, or despawns it if it's the one standing there. */
	void toggleSpawn(Boss boss)
	{
		clientThread.invoke(() ->
		{
			restoreAll();
			if (preview.getSpawned() == boss)
			{
				preview.despawn();
			}
			else
			{
				preview.spawn(boss);
			}
		});
	}

	/** While the world is greyed out, other players and all NPCs are hidden. */
	private boolean shouldDraw(Renderable renderable)
	{
		if (!preview.isShowing() || !greyWorld)
		{
			return true;
		}
		if (renderable instanceof NPC)
		{
			return false;
		}
		return !(renderable instanceof Player) || renderable == client.getLocalPlayer();
	}

	private boolean visionImpaired()
	{
		return developerMode && config.visionImpaired();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!RaidTeacherConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		greyWorld = config.greyWorld();
		SwingUtilities.invokeLater(() -> panel.refresh(config));
		if (!visionImpaired())
		{
			clientThread.invoke(this::restoreAll);
		}
	}

	@Subscribe
	public void onBeforeRender(BeforeRender event)
	{
		if (!visionImpaired() || preview.isRunning())
		{
			return;
		}
		for (Projectile projectile : client.getProjectiles())
		{
			Integer hue = OlmColours.PROJECTILES.get(projectile.getId());
			if (hue == null)
			{
				continue;
			}
			Model model = projectile.getModel();
			if (model == null)
			{
				continue;
			}
			recolour(model.getFaceColors1(), hue);
			recolour(model.getFaceColors2(), hue);
			recolour(model.getFaceColors3(), hue);
		}
	}

	private void recolour(int[] colours, int hue)
	{
		if (colours == null || originals.containsKey(colours))
		{
			return;
		}
		originals.put(colours, colours.clone());
		for (int i = 0; i < colours.length; i++)
		{
			colours[i] = OlmColours.recolour(colours[i], hue);
		}
	}

	private void restoreAll()
	{
		originals.forEach((colours, original) -> System.arraycopy(original, 0, colours, 0, colours.length));
		originals.clear();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		preview.onGameTick();
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		preview.onClientTick();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// Loading a new area moves the scene under anything we've placed in it.
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			preview.despawn();
		}
	}
}
