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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Model;
import net.runelite.api.Perspective;
import net.runelite.api.Projectile;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Draws a thick coloured outline around Olm's projectiles so they stand out from the room. */
class OlmOutlineOverlay extends Overlay
{
	private static final BasicStroke INNER = new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
	private static final BasicStroke OUTER = new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

	private final Client client;
	private final RaidTeacherConfig config;
	private final OlmDemo demo;

	@Inject
	OlmOutlineOverlay(Client client, RaidTeacherConfig config, OlmDemo demo)
	{
		this.client = client;
		this.config = config;
		this.demo = demo;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (!config.visionImpaired() || demo.isRunning())
		{
			return null;
		}
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		for (Projectile projectile : client.getProjectiles())
		{
			Integer hue = OlmColours.PROJECTILES.get(projectile.getId());
			if (hue == null)
			{
				continue;
			}
			Polygon hull = hull(projectile);
			if (hull == null)
			{
				continue;
			}
			Color colour = OlmColours.outline(hue);
			g.setColor(new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), 110));
			g.fill(hull);
			g.setStroke(OUTER);
			g.setColor(Color.BLACK);
			g.draw(hull);
			g.setStroke(INNER);
			g.setColor(colour);
			g.draw(hull);
		}
		return null;
	}

	private Polygon hull(Projectile projectile)
	{
		Model model = projectile.getModel();
		if (model == null)
		{
			return null;
		}
		int count = model.getVerticesCount();
		int[] xs = new int[count];
		int[] ys = new int[count];
		Perspective.modelToCanvas(client, count, (int) projectile.getX(), (int) projectile.getY(),
			(int) projectile.getZ(), projectile.getOrientation(),
			model.getVerticesX(), model.getVerticesZ(), model.getVerticesY(), xs, ys);

		List<int[]> points = new ArrayList<>();
		for (int i = 0; i < count; i++)
		{
			if (xs[i] != Integer.MIN_VALUE && ys[i] != Integer.MIN_VALUE)
			{
				points.add(new int[]{xs[i], ys[i]});
			}
		}
		if (points.size() < 3)
		{
			return null;
		}
		return convexHull(points);
	}

	// Andrew's monotone chain.
	static Polygon convexHull(List<int[]> points)
	{
		points.sort(Comparator.<int[]>comparingInt(p -> p[0]).thenComparingInt(p -> p[1]));
		int n = points.size();
		int[][] hull = new int[2 * n][];
		int k = 0;
		for (int i = 0; i < n; i++)
		{
			while (k >= 2 && cross(hull[k - 2], hull[k - 1], points.get(i)) <= 0)
			{
				k--;
			}
			hull[k++] = points.get(i);
		}
		for (int i = n - 2, t = k + 1; i >= 0; i--)
		{
			while (k >= t && cross(hull[k - 2], hull[k - 1], points.get(i)) <= 0)
			{
				k--;
			}
			hull[k++] = points.get(i);
		}
		Polygon polygon = new Polygon();
		for (int i = 0; i < k - 1; i++)
		{
			polygon.addPoint(hull[i][0], hull[i][1]);
		}
		return polygon;
	}

	private static long cross(int[] o, int[] a, int[] b)
	{
		return (long) (a[0] - o[0]) * (b[1] - o[1]) - (long) (a[1] - o[1]) * (b[0] - o[0]);
	}
}
