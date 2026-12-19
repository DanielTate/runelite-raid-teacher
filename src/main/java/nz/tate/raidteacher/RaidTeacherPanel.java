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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.Getter;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Raid;

/** The sidebar: a tab per raid, then a card per boss with a button per attack. */
class RaidTeacherPanel extends PluginPanel
{

	private final RaidTeacherPlugin plugin;
	@Getter
	private final List<Raid> raids = Catalogue.raids();
	private final JPanel bosses = PanelStyle.column(PanelStyle.GAP);
	private final PanelStyle.Switch visionImpaired;
	private final PanelStyle.Switch showRoom;
	private final PanelStyle.Switch greyWorld;
	private Raid raid = raids.get(0);
	private volatile Boss spawned;
	// Developer mode only: null otherwise.
	private final IdChecker idChecker;

	@Inject
	RaidTeacherPanel(RaidTeacherConfig config, ConfigManager configManager, RaidTeacherPlugin plugin,
		@Named("developerMode") boolean developerMode)
	{
		this.plugin = plugin;
		idChecker = developerMode ? new IdChecker(plugin) : null;
		visionImpaired = new PanelStyle.Switch(config.visionImpaired());
		visionImpaired.onChange(on -> configManager.setConfiguration(RaidTeacherConfig.GROUP, "visionImpaired", on));
		showRoom = new PanelStyle.Switch(config.showRoom());
		showRoom.onChange(on -> configManager.setConfiguration(RaidTeacherConfig.GROUP, "showRoom", on));
		greyWorld = new PanelStyle.Switch(config.greyWorld());
		greyWorld.onChange(on -> configManager.setConfiguration(RaidTeacherConfig.GROUP, "greyWorld", on));

		setLayout(new BorderLayout(0, PanelStyle.GAP));
		setBorder(new EmptyBorder(10, 10, 10, 10));

		JPanel sections = PanelStyle.column(PanelStyle.GAP);
		sections.add(header());
		sections.add(reportRow());
		JPanel simulation = PanelStyle.column(10);
		simulation.add(PanelStyle.toggle(showRoom, "Show the room", "Edges, key spots, attack tiles"));
		simulation.add(PanelStyle.toggle(greyWorld, "Grey out the world", "Hides other players and NPCs"));
		sections.add(PanelStyle.card("Simulation", null, simulation));
		if (developerMode)
		{
			// Up top, so it's in reach while clicking attacks.
			sections.add(PanelStyle.card("ID checker (dev only)", null, idChecker));
		}
		sections.add(raidTabs());
		sections.add(bosses);
		if (developerMode)
		{
			sections.add(PanelStyle.card("Accessibility (dev only)", null, accessibilityArea()));
		}
		add(sections, BorderLayout.NORTH);
		showRaid(raid);
	}

	private JComponent raidTabs()
	{
		JPanel tabs = new JPanel(new GridLayout(1, 0, 6, 0));
		tabs.setOpaque(false);
		for (Raid r : raids)
		{
			tabs.add(PanelStyle.button(r.shortName, r.name, () -> showRaid(r), () -> raid == r));
		}
		return tabs;
	}

	private void showRaid(Raid r)
	{
		raid = r;
		bosses.removeAll();
		JPanel title = new JPanel(new BorderLayout());
		title.setOpaque(false);
		title.add(PanelStyle.heading(r.name), BorderLayout.WEST);
		title.add(PanelStyle.link("Stop", "Stop the attack playing", plugin::stop), BorderLayout.EAST);
		bosses.add(title);
		if (r.bosses.isEmpty())
		{
			bosses.add(PanelStyle.small("Coming soon"));
		}
		for (Boss boss : r.bosses)
		{
			bosses.add(PanelStyle.card(boss.name,
				PanelStyle.link("Play all", "Play every " + boss.name + " attack in turn", () -> plugin.play(boss, boss.attacks)),
				attackGrid(boss)));
		}
		revalidate();
		repaint();
	}

	/** Called when a boss is spawned or despawned, from here or by the game (logging out). */
	void showSpawned(Boss boss)
	{
		spawned = boss;
		bosses.repaint();
	}

	private JComponent attackGrid(Boss boss)
	{
		JPanel grid = new JPanel(new GridLayout(0, 2, 6, 6));
		grid.setOpaque(false);
		// Orange and reading Despawn while the boss is spawned.
		grid.add(PanelStyle.onOffButton("Spawn", "Despawn", "Leave " + boss.name + " standing near you between attacks."
				+ " Click again to remove it.", () -> plugin.toggleSpawn(boss), () -> spawned == boss));
		for (Attack attack : boss.attacks)
		{
			grid.add(PanelStyle.button(attack.name, "<html>" + attack.does + "<br>" + attack.tip + "</html>",
				() ->
				{
					plugin.play(boss, List.of(attack));
					if (idChecker != null)
					{
						idChecker.load(boss, attack);
					}
				}));
		}
		return grid;
	}

	private JComponent accessibilityArea()
	{
		JPanel area = PanelStyle.column(10);
		area.add(PanelStyle.toggle(visionImpaired, "I'm vision impaired", "Outlines Olm's attacks"));
		area.add(PanelStyle.small("Red melee, green ranged, blue magic"));
		return area;
	}

	/**
	 * Wrong animations are reported by players, so anyone can help fix the data. Report opens
	 * GitHub's form filled in with the last attack; Copy is for pasting the same details.
	 */
	private JComponent reportRow()
	{
		JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		links.setOpaque(false);
		links.add(PanelStyle.small("Looks wrong? "));
		links.add(PanelStyle.link("Report it", "Play the attack, then click: opens a GitHub issue with its details filled in",
			() -> plugin.report(true)));
		links.add(PanelStyle.small(" or "));
		links.add(PanelStyle.link("copy details", "Copies the last attack's details, to paste into an issue",
			() -> plugin.report(false)));
		return links;
	}

	private static JComponent header()
	{
		JLabel title = new JLabel("Raid Teacher");
		title.setFont(FontManager.getRunescapeBoldFont().deriveFont(16f));
		title.setForeground(Color.WHITE);
		JPanel header = PanelStyle.column(2);
		header.add(title);
		header.add(PanelStyle.small("Click an attack to see it, on your screen only"));

		return header;
	}

	/** Keeps the switch in step when the setting is changed elsewhere. */
	void refresh(RaidTeacherConfig config)
	{
		visionImpaired.setOn(config.visionImpaired());
		showRoom.setOn(config.showRoom());
		greyWorld.setOn(config.greyWorld());
	}
}
