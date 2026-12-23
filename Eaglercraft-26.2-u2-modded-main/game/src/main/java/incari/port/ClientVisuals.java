package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.util.ARGB;

/** Display-only parameters for sky tint and block outlines. */
public final class ClientVisuals {
    private static final float[] WIDTHS={1.0F,2.0F,2.5F,4.0F,6.0F};
    private static int widthIndex=2, opacity=90, skyMix=35;
    private static boolean loaded;
    private ClientVisuals() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.visuals");
            if (b==null || b.length>64) return;
            String[] p=new String(b,StandardCharsets.UTF_8).split(",");
            int w=Integer.parseInt(p[0]),o=Integer.parseInt(p[1]),s=Integer.parseInt(p[2]);
            if (w>=0 && w<WIDTHS.length && o>=10 && o<=100 && s>=0 && s<=100) {
                widthIndex=w; opacity=o; skyMix=s;
            }
        } catch (RuntimeException ignored) {}
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.visuals",(widthIndex+","+opacity+","+skyMix).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static float width() { load(); return WIDTHS[widthIndex]; }
    public static int opacity() { load(); return opacity; }
    public static int skyMix() { load(); return skyMix; }
    public static void nextWidth() { load(); widthIndex=(widthIndex+1)%WIDTHS.length; save(); }
    public static void nextOpacity() { load(); opacity=opacity>=100?10:Math.min(100,opacity+10); save(); }
    public static void nextSkyMix() { load(); skyMix=skyMix>=100?0:Math.min(100,skyMix+10); save(); }
    public static int outlineColor() { load(); return ((opacity*255/100)<<24)|ClientTheme.get().accent(); }
    public static int skyColor(int original) {
        load();
        return ARGB.srgbLerp(skyMix/100f,original,ClientTheme.opaque(ClientTheme.get().accent()));
    }
}
