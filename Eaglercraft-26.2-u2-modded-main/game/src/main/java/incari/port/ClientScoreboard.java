package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Sidebar position is relative to the screen so it survives GUI scale changes. */
public final class ClientScoreboard {
    private static boolean loaded;
    private static int x,y,scale=100;
    private ClientScoreboard() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] data=EagRuntime.getStorage("incari.port.sidebar");
            if (data==null || data.length>64) return;
            String[] p=new String(data,StandardCharsets.UTF_8).split(",");
            x=clamp(Integer.parseInt(p[0]),-90,90);
            y=clamp(Integer.parseInt(p[1]),-90,90);
            scale=clamp(Integer.parseInt(p[2]),50,150);
        } catch (RuntimeException ignored) {}
    }
    private static int clamp(int n,int min,int max) { return Math.max(min,Math.min(max,n)); }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.sidebar",(x+","+y+","+scale).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static int scale() { load(); return scale; }
    public static int x() { load(); return x; }
    public static int y() { load(); return y; }
    public static void move(int dx,int dy) { load(); x=clamp(x+dx,-90,90); y=clamp(y+dy,-90,90); save(); }
    public static void resize() { load(); scale=scale>=150?50:scale+10; save(); }
    public static void reset() { x=y=0; scale=100; save(); }
    public static void push(GuiGraphicsExtractor g) {
        load();
        float w=g.guiWidth(), h=g.guiHeight(), s=scale/100f;
        g.pose().pushMatrix();
        g.pose().translate(w*x/100f,h*y/100f);
        g.pose().translate(w,h/2);
        g.pose().scale(s,s);
        g.pose().translate(-w,-h/2);
    }
    public static void pop(GuiGraphicsExtractor g) { g.pose().popMatrix(); }
}
