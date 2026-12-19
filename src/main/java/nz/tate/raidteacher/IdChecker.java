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
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.ui.ColorScheme;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;

/**
 * Developer mode only, never in a release: checks an attack's IDs in game. Click an attack,
 * step its idle, animation, projectile and impact through the game's named IDs (optionally
 * only names containing the filter), play it, and copy the right ones as catalogue code.
 */
class IdChecker extends JPanel
{
	private static final NavigableMap<Integer, String> ANIMATIONS = names(AnimationID.class);
	private static final NavigableMap<Integer, String> SPOTANIMS = names(SpotanimID.class);

	private final RaidTeacherPlugin plugin;
	private final JLabel title = PanelStyle.small("Click an attack above to load it");
	private final JTextField filter = new JTextField();
	private final Row idle = new Row("Idle", ANIMATIONS);
	private final Row animation = new Row("Animation", ANIMATIONS);
	private final Row projectile = new Row("Projectile", SPOTANIMS);
	private final Row impact = new Row("Impact", SPOTANIMS);
	private Boss boss;
	private Attack attack;

	IdChecker(RaidTeacherPlugin plugin)
	{
		super(new BorderLayout());
		this.plugin = plugin;
		setOpaque(false);
		JPanel column = PanelStyle.column(8);
		column.add(title);
		filter.setBackground(ColorScheme.DARK_GRAY_COLOR);
		filter.setForeground(Color.WHITE);
		filter.setCaretColor(Color.WHITE);
		filter.setBorder(new EmptyBorder(3, 4, 3, 4));
		filter.setToolTipText("Only step through names containing this, e.g. VERZIK");
		column.add(PanelStyle.small("Filter names (e.g. VERZIK)"));
		column.add(PanelStyle.fixedHeight(filter));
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
		StringBuilder code = new StringBuilder("// " + boss.name + ": " + attack.name
			+ ", idle " + code("AnimationID", ANIMATIONS, idle.value) + "\n");
		if (animation.value != -1)
		{
			code.append(".anim(").append(code("AnimationID", ANIMATIONS, animation.value)).append(")");
		}
		if (projectile.value != -1)
		{
			code.append(".proj(").append(code("SpotanimID", SPOTANIMS, projectile.value)).append(")");
		}
		if (impact.value != -1)
		{
			code.append(".impact(").append(code("SpotanimID", SPOTANIMS, impact.value)).append(")");
		}
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(code.toString()), null);
	}

	private static String code(String type, Map<Integer, String> names, int id)
	{
		String name = names.get(id);
		return id == -1 ? "-1" : name != null ? type + "." + name : String.valueOf(id);
	}

	/** Every public int constant of a gameval class, by value. */
	private static NavigableMap<Integer, String> names(Class<?> type)
	{
		NavigableMap<Integer, String> names = new TreeMap<>();
		for (Field field : type.getFields())
		{
			if (Modifier.isStatic(field.getModifiers()) && field.getType() == int.class)
			{
				try
				{
					names.putIfAbsent(field.getInt(null), field.getName());
				}
				catch (IllegalAccessException ignored)
				{
					// Public fields only; nothing to skip.
				}
			}
		}
		return names;
	}

	/** One ID: a name, previous and next buttons, and the number, which can be typed. */
	private final class Row extends JPanel
	{
		private final NavigableMap<Integer, String> names;
		private final JTextField number = new JTextField();
		private final JLabel name = PanelStyle.small("-");
		private int value = -1;

		Row(String label, NavigableMap<Integer, String> names)
		{
			super(new BorderLayout(0, 2));
			this.names = names;
			setOpaque(false);
			JPanel top = new JPanel(new BorderLayout(4, 0));
			top.setOpaque(false);
			JLabel heading = PanelStyle.text(label);
			heading.setPreferredSize(new Dimension(70, 20));
			top.add(heading, BorderLayout.WEST);
			JPanel stepper = new JPanel(new BorderLayout(2, 0));
			stepper.setOpaque(false);
			number.setHorizontalAlignment(SwingConstants.CENTER);
			number.setBackground(ColorScheme.DARK_GRAY_COLOR);
			number.setForeground(Color.WHITE);
			number.setCaretColor(Color.WHITE);
			number.setBorder(new EmptyBorder(2, 2, 2, 2));
			number.addActionListener(e -> typed());
			stepper.add(arrow("<", "Previous name", this::previous), BorderLayout.WEST);
			stepper.add(number, BorderLayout.CENTER);
			stepper.add(arrow(">", "Next name", this::next), BorderLayout.EAST);
			top.add(stepper, BorderLayout.CENTER);
			add(top, BorderLayout.NORTH);
			add(name, BorderLayout.CENTER);
		}

		void set(int id)
		{
			value = id;
			number.setText(String.valueOf(id));
			String n = id == -1 ? "none" : names.getOrDefault(id, "no name");
			name.setText(n);
			name.setToolTipText(n);
		}

		private void typed()
		{
			try
			{
				set(Integer.parseInt(number.getText().trim()));
			}
			catch (NumberFormatException e)
			{
				set(value);
			}
		}

		private void next()
		{
			step(id -> names.higherKey(id), Integer.MIN_VALUE);
		}

		private void previous()
		{
			step(id -> names.lowerKey(id), Integer.MAX_VALUE);
		}

		/** Moves to the next named ID that matches the filter; past the end goes to none (-1). */
		private void step(java.util.function.IntFunction<Integer> move, int wrap)
		{
			String match = filter.getText().trim().toUpperCase();
			Integer id = value == -1 ? move.apply(wrap) : move.apply(value);
			while (id != null && !match.isEmpty() && !names.get(id).contains(match))
			{
				id = move.apply(id);
			}
			set(id == null ? -1 : id);
		}

		private JComponent arrow(String text, String tooltip, Runnable action)
		{
			JComponent button = PanelStyle.button(text, tooltip, action);
			button.setPreferredSize(new Dimension(28, button.getPreferredSize().height));
			return button;
		}
	}
}
