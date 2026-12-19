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
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.Stroke;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Model;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import nz.tate.raidteacher.Catalogue.Mark;
import nz.tate.raidteacher.Catalogue.Room;

/**
 * Draws the boss's room on the ground around the viewer: its edges, its fixed spots (pillars,
 * Olm's hands) and the tiles the attack playing now lands on.
 */
class RoomOverlay extends Overlay
{
	private static final Color EDGE = new Color(255, 154, 31);
	private static final Stroke DASHED = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
		10, new float[]{12, 8}, 0);
	private static final Stroke THIN = new BasicStroke(2);
	private static final Color DIM = new Color(28, 28, 28, 185);

	private final Client client;
	private final Preview preview;
	private final RaidTeacherConfig config;

	@Inject
	RoomOverlay(Client client, Preview preview, RaidTeacherConfig config)
	{
		this.client = client;
		this.preview = preview;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Room room = preview.getRoom();
		WorldPoint corner = preview.getRoomCorner();
		WorldView view = client.getTopLevelWorldView();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		if (config.greyWorld() && preview.isShowing() && view != null)
		{
			dimWorld(g, view, room, corner);
		}
		if (config.showRoom() && room != null && corner != null && view != null)
		{
			for (Mark mark : room.marks)
			{
				WorldPoint sw = corner.dx(mark.x).dy(mark.y);
				fill(g, view, sw, mark.w, mark.h, alpha(mark.colour, 50));
				outline(g, view, sw, mark.w, mark.h, mark.colour, THIN);
				label(g, view, sw.dx(mark.w / 2).dy(mark.h / 2), mark.label, mark.colour);
			}
			outline(g, view, corner, room.width, room.depth, EDGE, DASHED);
		}
		List<WorldPoint> marked = preview.getMarked();
		Color colour = preview.getMarkedColour();
		if (view != null && colour != null)
		{
			for (WorldPoint tile : marked)
			{
				LocalPoint local = LocalPoint.fromWorld(view, tile);
				Polygon poly = local == null ? null : Perspective.getCanvasTilePoly(client, local);
				if (poly != null)
				{
					OverlayUtil.renderPolygon(g, poly, colour, alpha(colour, 90), THIN);
				}
			}
		}
		return null;
	}

	/**
	 * Washes the game view in dark grey, leaving the room's floor and the boss clear, so the
	 * eye goes to the lesson. A plugin can't recolour the 3D scene itself, so this is drawn over
	 * it; the room's outline and marks are drawn on top afterwards.
	 */
	private void dimWorld(Graphics2D g, WorldView view, Room room, WorldPoint corner)
	{
		Area dim = new Area(new Rectangle(client.getViewportXOffset(), client.getViewportYOffset(),
			client.getViewportWidth(), client.getViewportHeight()));
		if (room != null && corner != null)
		{
			Polygon floor = floor(view, corner, room.width, room.depth);
			if (floor != null)
			{
				dim.subtract(new Area(floor));
			}
		}
		if (room != null && corner != null)
		{
			for (Mark mark : room.marks)
			{
				Polygon spot = floor(view, corner.dx(mark.x).dy(mark.y), mark.w, mark.h);
				if (spot != null)
				{
					dim.subtract(new Area(spot));
				}
			}
		}
		for (Preview.Placed prop : preview.getProps())
		{
			clear(dim, view, prop.object, prop.at);
		}
		clear(dim, view, preview.getModel(), preview.getModelLocation());
		g.setColor(DIM);
		g.fill(dim);
	}

	/** Takes a model's outline on screen out of the dimmed area. */
	private void clear(Area dim, WorldView view, RuneLiteObject object, LocalPoint at)
	{
		Model model = object == null || !object.isActive() ? null : object.getModel();
		if (model != null && at != null)
		{
			Shape hull = Perspective.getClickbox(client, view, model, object.getOrientation(), at.getX(), at.getY(),
				Perspective.getTileHeight(client, at, view.getPlane()));
			if (hull != null)
			{
				dim.subtract(new Area(hull));
			}
		}
	}

	/**
	 * The area's outline on screen, walking its edge tile by tile. Points that can't be
	 * projected (behind the camera) are skipped, so a big room still gets most of its shape;
	 * null only if fewer than three points project.
	 */
	private Polygon floor(WorldView view, WorldPoint sw, int w, int h)
	{
		LocalPoint base = LocalPoint.fromWorld(view, sw);
		if (base == null)
		{
			return null;
		}
		int x0 = base.getX() - Perspective.LOCAL_HALF_TILE_SIZE;
		int y0 = base.getY() - Perspective.LOCAL_HALF_TILE_SIZE;
		int tile = Perspective.LOCAL_TILE_SIZE;
		Polygon poly = new Polygon();
		int plane = view.getPlane();
		int[][] walk = new int[2 * (w + h)][];
		int n = 0;
		for (int i = 0; i < w; i++)
		{
			walk[n++] = new int[]{x0 + i * tile, y0};
		}
		for (int i = 0; i < h; i++)
		{
			walk[n++] = new int[]{x0 + w * tile, y0 + i * tile};
		}
		for (int i = w; i > 0; i--)
		{
			walk[n++] = new int[]{x0 + i * tile, y0 + h * tile};
		}
		for (int i = h; i > 0; i--)
		{
			walk[n++] = new int[]{x0, y0 + i * tile};
		}
		for (int[] p : walk)
		{
			Point canvas = Perspective.localToCanvas(client, new LocalPoint(p[0], p[1], view), plane);
			if (canvas != null)
			{
				poly.addPoint(canvas.getX(), canvas.getY());
			}
		}
		return poly.npoints >= 3 ? poly : null;
	}

	/** Shades every tile of the area. */
	private void fill(Graphics2D g, WorldView view, WorldPoint sw, int w, int h, Color colour)
	{
		g.setColor(colour);
		for (int x = 0; x < w; x++)
		{
			for (int y = 0; y < h; y++)
			{
				LocalPoint local = LocalPoint.fromWorld(view, sw.dx(x).dy(y));
				Polygon poly = local == null ? null : Perspective.getCanvasTilePoly(client, local);
				if (poly != null)
				{
					g.fill(poly);
				}
			}
		}
	}

	/**
	 * Draws the area's edge one tile side at a time, each following the ground's height, so the
	 * line hugs hills and still shows when part of the area is off screen.
	 */
	private void outline(Graphics2D g, WorldView view, WorldPoint sw, int w, int h, Color colour, Stroke stroke)
	{
		LocalPoint base = LocalPoint.fromWorld(view, sw);
		if (base == null)
		{
			return;
		}
		int x0 = base.getX() - Perspective.LOCAL_HALF_TILE_SIZE;
		int y0 = base.getY() - Perspective.LOCAL_HALF_TILE_SIZE;
		int tile = Perspective.LOCAL_TILE_SIZE;
		g.setColor(colour);
		g.setStroke(stroke);
		for (int i = 0; i < w; i++)
		{
			side(g, view, x0 + i * tile, y0, x0 + (i + 1) * tile, y0);
			side(g, view, x0 + i * tile, y0 + h * tile, x0 + (i + 1) * tile, y0 + h * tile);
		}
		for (int i = 0; i < h; i++)
		{
			side(g, view, x0, y0 + i * tile, x0, y0 + (i + 1) * tile);
			side(g, view, x0 + w * tile, y0 + i * tile, x0 + w * tile, y0 + (i + 1) * tile);
		}
	}

	private void side(Graphics2D g, WorldView view, int ax, int ay, int bx, int by)
	{
		int plane = view.getPlane();
		Point a = Perspective.localToCanvas(client, new LocalPoint(ax, ay, view), plane);
		Point b = Perspective.localToCanvas(client, new LocalPoint(bx, by, view), plane);
		if (a != null && b != null)
		{
			g.drawLine(a.getX(), a.getY(), b.getX(), b.getY());
		}
	}

	private void label(Graphics2D g, WorldView view, WorldPoint tile, String text, Color colour)
	{
		LocalPoint local = LocalPoint.fromWorld(view, tile);
		Point at = local == null ? null : Perspective.getCanvasTextLocation(client, g, local, text, 0);
		if (at != null)
		{
			OverlayUtil.renderTextLocation(g, at, text, colour);
		}
	}

	private static Color alpha(Color colour, int alpha)
	{
		return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), alpha);
	}
}
