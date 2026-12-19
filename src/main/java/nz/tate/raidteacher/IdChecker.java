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
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;

/**
 * Developer mode only: checks an attack's IDs in game. Click an attack, step its idle,
 * animation, projectile and impact up or down (or type one), play it, and copy the right ones
 * as catalogue code. Plugins may not use reflection, so the game's names for the IDs aren't
 * shown; look them up in RuneLite's gameval classes.
 */
class IdChecker extends JPanel
{
	private final RaidTeacherPlugin plugin;
	private final JLabel title = PanelStyle.small("Click an attack above to load it");
	private final Row idle = new Row("Idle");
	private final Row animation = new Row("Animation");
	private final Row projectile = new Row("Projectile");
	private final Row impact = new Row("Impact");
	private Boss boss;
	private Attack attack;

	IdChecker(RaidTeacherPlugin plugin)
	{
		super(new BorderLayout());
		this.plugin = plugin;
		setOpaque(false);
		JPanel column = PanelStyle.column(8);
		column.add(title);
		for (Row row : new Row[]{idle, animation, projectile, impact})
		{
			column.add(row);
		}
		JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
		buttons.setOpaque(false);
		buttons.add(PanelStyle.button("Play", "Play the attack with these IDs", this::play));
		buttons.add(PanelStyle.button("Copy", "Copy these IDs as catalogue code", this::copy));
		buttons.add(PanelStyle.button("Reset", "Back to the catalogue's IDs", () -> load(boss, attack)));
		column.add(buttons);
		add(column, BorderLayout.NORTH);
	}

	/** Loads the attack just clicked. */
	void load(Boss boss, Attack attack)
	{
		if (boss == null || attack == null)
		{
			return;
		}
		this.boss = boss;
		this.attack = attack;
		title.setText(boss.name + ": " + attack.name + (attack.olm != null ? " (Olm routine: IDs are fixed)" : ""));
		idle.set(attack.npc != -1 ? attack.idle : boss.idle);
		animation.set(attack.animation);
		projectile.set(attack.projectile);
		impact.set(attack.impact);
	}

	private void play()
	{
		if (boss == null || attack == null || attack.olm != null)
		{
			return;
		}
		plugin.play(boss, List.of(edited()));
	}

	/** A copy of the attack with the IDs shown here. */
	private Attack edited()
	{
		Attack copy = Catalogue.attack(attack.name, attack.prayer, attack.does, attack.tip)
			.anim(animation.value).proj(projectile.value).impact(impact.value).release(attack.release);
		copy.npc = attack.npc != -1 ? attack.npc : boss.npc;
		copy.idle = idle.value;
		copy.tiles = attack.tiles;
		copy.tileColour = attack.tileColour;
		return copy;
	}

	private void copy()
	{
		if (attack == null)
		{
			return;
		}
		StringBuilder code = new StringBuilder("// " + boss.name + ": " + attack.name + ", idle " + idle.value + "\n");
		if (animation.value != -1)
		{
			code.append(".anim(").append(animation.value).append(")");
		}
		if (projectile.value != -1)
		{
			code.append(".proj(").append(projectile.value).append(")");
		}
		if (impact.value != -1)
		{
			code.append(".impact(").append(impact.value).append(")");
		}
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(code.toString()), null);
	}

	/** One ID: previous and next buttons, and the number, which can be typed (-1 for none). */
	private static final class Row extends JPanel
	{
		private final JTextField number = new JTextField();
		private int value = -1;

		Row(String label)
		{
			super(new BorderLayout(4, 0));
			setOpaque(false);
			JLabel heading = PanelStyle.text(label);
			heading.setPreferredSize(new Dimension(70, 20));
			add(heading, BorderLayout.WEST);
			JPanel stepper = new JPanel(new BorderLayout(2, 0));
			stepper.setOpaque(false);
			number.setHorizontalAlignment(SwingConstants.CENTER);
			number.setBackground(ColorScheme.DARK_GRAY_COLOR);
			number.setForeground(Color.WHITE);
			number.setCaretColor(Color.WHITE);
			number.setBorder(new EmptyBorder(2, 2, 2, 2));
			number.addActionListener(e -> typed());
			stepper.add(arrow("<", "One down", () -> set(Math.max(-1, value - 1))), BorderLayout.WEST);
			stepper.add(number, BorderLayout.CENTER);
			stepper.add(arrow(">", "One up", () -> set(value + 1)), BorderLayout.EAST);
			add(stepper, BorderLayout.CENTER);
		}

		void set(int id)
		{
			value = id;
			number.setText(String.valueOf(id));
		}

		private void typed()
		{
			try
			{
				set(Math.max(-1, Integer.parseInt(number.getText().trim())));
			}
			catch (NumberFormatException e)
			{
				set(value);
			}
		}

		private static JComponent arrow(String text, String tooltip, Runnable action)
		{
			JComponent button = PanelStyle.button(text, tooltip, action);
			button.setPreferredSize(new Dimension(28, button.getPreferredSize().height));
			return button;
		}
	}
}
