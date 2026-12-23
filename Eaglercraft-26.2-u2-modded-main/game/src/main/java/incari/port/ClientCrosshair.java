package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Screen-space crosshair. The game's attack indicator remains independent. */
public final class ClientCrosshair {
    private ClientCrosshair() {}
    public static void draw(GuiGraphicsExtractor g) {
        int x = g.guiWidth()/2, y = g.guiHeight()/2;
        int s = ClientSettings.size(), c = ClientSettings.color();
        switch (ClientSettings.crosshair()) {
            case DOT -> g.fill(x-1,y-1,x+2,y+2,c);
            case CROSS, T -> {
                g.fill(x-s,y,x-2,y+1,c); g.fill(x+3,y,x+s+1,y+1,c);
                g.fill(x,y+3,x+1,y+s+1,c);
                if (ClientSettings.crosshair()==ClientSettings.Crosshair.CROSS) g.fill(x,y-s,x+1,y-2,c);
            }
            case CIRCLE -> {
                for (int dx=-s; dx<=s; dx++) for (int dy=-s; dy<=s; dy++) {
                    double d = dx*dx+dy*dy;
                    if (d >= (s-1)*(s-1) && d <= s*s) g.fill(x+dx,y+dy,x+dx+1,y+dy+1,c);
                }
            }
        }
    }
}
