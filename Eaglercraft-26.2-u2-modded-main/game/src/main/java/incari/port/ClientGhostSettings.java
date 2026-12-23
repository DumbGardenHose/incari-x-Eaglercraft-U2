package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;

/** Appearance of the local schematic preview. */
public final class ClientGhostSettings {
    private static boolean loaded, outlines;
    private static int opacity=40;
    private ClientGhostSettings() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.ghosts");
            if (b==null || b.length>32) return;
            String[] s=new String(b,StandardCharsets.UTF_8).split(",");
            opacity=Math.max(10,Math.min(90,Integer.parseInt(s[0])));
            outlines=Boolean.parseBoolean(s[1]);
        } catch (RuntimeException ignored) {}
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.ghosts",(opacity+","+outlines).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static int opacity() { load(); return opacity; }
    public static boolean outlines() { load(); return outlines; }
    public static void nextOpacity() { load(); opacity=opacity>=90?10:opacity+10; save(); }
    public static void toggleOutlines() { load(); outlines=!outlines; save(); }
}
