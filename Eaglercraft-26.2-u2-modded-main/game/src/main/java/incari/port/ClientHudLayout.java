package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;

/** Scale applies to client HUD elements and their drag bounds. */
public final class ClientHudLayout {
    private static final int[] SCALES={80,100,120,140};
    private static int index=1;
    private static boolean loaded;
    private ClientHudLayout() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] data=EagRuntime.getStorage("incari.port.hudscale");
            if (data!=null && data.length<4) {
                int n=Integer.parseInt(new String(data,StandardCharsets.UTF_8));
                for (int i=0;i<SCALES.length;i++) if (SCALES[i]==n) index=i;
            }
        } catch (RuntimeException ignored) {}
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.hudscale",Integer.toString(SCALES[index]).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static int percent() { load(); return SCALES[index]; }
    public static float scale() { return percent()/100F; }
    public static void next() { load(); index=(index+1)%SCALES.length; save(); }
    public static void reset() { load(); index=1; save(); }
}
