package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import org.joml.Vector4f;

/** Local enchantment shimmer color. The zero alpha selects recoloring in the glint shader. */
public final class ClientGlint {
    private static final int[] COLORS={0x7FC8FF,0xB594FF,0x67E6A5,0xFF9AC3,0xFFBC68,0xFFFFFF};
    private static int index;
    private static boolean loaded;
    private static Vector4f color;
    private ClientGlint() {}
    private static void update() {
        int rgb=COLORS[index];
        color=new Vector4f(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,0f);
    }
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.glint");
            if (b!=null && b.length<4) index=Math.floorMod(Integer.parseInt(new String(b,StandardCharsets.UTF_8)),COLORS.length);
        } catch (RuntimeException ignored) {}
        update();
    }
    public static String label() { load(); return String.format(java.util.Locale.ROOT,"#%06X",COLORS[index]); }
    public static void next() {
        load(); index=(index+1)%COLORS.length; update();
        try { EagRuntime.setStorage("incari.port.glint",Integer.toString(index).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static Vector4f modulator() {
        if (!ClientSettings.on(ClientSettings.Toggle.GLINT_COLOR)) return null;
        load(); return color;
    }
}
