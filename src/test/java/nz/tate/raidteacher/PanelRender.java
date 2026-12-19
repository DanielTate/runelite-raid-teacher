package nz.tate.raidteacher;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Proxy;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.laf.RuneLiteLAF;

/** Scratch: renders the sidebar to a PNG for a look before launching the client. */
public class PanelRender
{
	public static void main(String[] args) throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			RuneLiteLAF.setup();
			for (int r = 0; r < Catalogue.raids().size(); r++)
			{
				boolean on = true;
				RaidTeacherConfig config = (RaidTeacherConfig) Proxy.newProxyInstance(RaidTeacherConfig.class.getClassLoader(),
					new Class[]{RaidTeacherConfig.class}, (p, m, a) -> m.getReturnType() == boolean.class ? (Object) on : null);
				RaidTeacherPanel panel = new RaidTeacherPanel(config, null, new RaidTeacherPlugin(), true);
				try
				{
					java.lang.reflect.Method show = RaidTeacherPanel.class.getDeclaredMethod("showRaid", Catalogue.Raid.class);
					show.setAccessible(true);
					java.lang.reflect.Field raids = RaidTeacherPanel.class.getDeclaredField("raids");
					raids.setAccessible(true);
					Catalogue.Raid raid = ((java.util.List<Catalogue.Raid>) raids.get(panel)).get(r);
					show.invoke(panel, raid);
					// Shows the first boss spawned, to check the on state of its button.
					panel.showSpawned(raid.bosses.get(0));
				}
				catch (Exception e)
				{
					throw new RuntimeException(e);
				}
				panel.setSize(242, 2600);
				panel.doLayout();
				layout(panel);
				BufferedImage img = new BufferedImage(242, 2600, BufferedImage.TYPE_INT_ARGB);
				panel.printAll(img.getGraphics());
				try
				{
					ImageIO.write(img, "png", new File(args[0] + "/panel-" + r + ".png"));
				}
				catch (Exception e)
				{
					throw new RuntimeException(e);
				}
			}
		});
		System.exit(0);
	}

	private static void layout(java.awt.Container c)
	{
		c.doLayout();
		for (java.awt.Component child : c.getComponents())
		{
			if (child instanceof java.awt.Container)
			{
				layout((java.awt.Container) child);
			}
		}
	}
}
