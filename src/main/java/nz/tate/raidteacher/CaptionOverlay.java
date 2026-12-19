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
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;
import nz.tate.raidteacher.Catalogue.Attack;
import nz.tate.raidteacher.Catalogue.Boss;
import nz.tate.raidteacher.Catalogue.Prayer;

/** What the attack on screen is and what to do about it, at the top of the game view. */
class CaptionOverlay extends OverlayPanel
{
	private final Preview preview;
	private final RaidTeacherConfig config;

	@Inject
	CaptionOverlay(Preview preview, RaidTeacherConfig config)
	{
		this.preview = preview;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
		panelComponent.setPreferredSize(new Dimension(260, 0));
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Attack attack = preview.getCurrent();
		Boss boss = preview.getCurrentBoss();
		if (!config.captions() || attack == null || boss == null)
		{
			return null;
		}
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(boss.name + ": " + attack.name)
			.color(Color.WHITE)
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left(attack.does)
			.leftColor(Color.LIGHT_GRAY)
			.build());
		if (attack.prayer != Prayer.NONE)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(attack.prayer.label)
				.leftColor(attack.prayer.colour)
				.build());
		}
		panelComponent.getChildren().add(LineComponent.builder()
			.left(attack.tip)
			.leftColor(attack.prayer.colour)
			.build());
		return super.render(g);
	}
}
