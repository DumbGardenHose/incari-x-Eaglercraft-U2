package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.client.Minecraft;

/** Smooth client camera zoom with a configurable hold or toggle key. */
public final class ClientZoom {
    private static boolean loaded,toggle,ease=true,latched,wasDown;
    private static int amount=4;
    private static float shown=1;
    private static long last;
    private ClientZoom() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.zoom");
            if (b==null || b.length>64) return;
            String[] v=new String(b,StandardCharsets.UTF_8).split(",");
            amount=Math.max(2,Math.min(10,Integer.parseInt(v[0])));
            toggle=Boolean.parseBoolean(v[1]); ease=Boolean.parseBoolean(v[2]);
        } catch (RuntimeException ignored) {}
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.zoom",(amount+","+toggle+","+ease).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static int amount() { load(); return amount; }
    public static boolean toggleMode() { load(); return toggle; }
    public static boolean easing() { load(); return ease; }
    public static void nextAmount() { load(); amount=amount>=10?2:amount+1; save(); }
    public static void toggleModeSetting() { load(); toggle=!toggle; latched=wasDown=false; save(); }
    public static void toggleEase() { load(); ease=!ease; save(); }
    public static float factor(Minecraft mc) {
        load();
        if (!ClientSettings.on(ClientSettings.Toggle.ZOOM)) {
            latched=wasDown=false; shown=1; last=0; return 1;
        }
        boolean down=mc.gui.screen()==null && mc.options.keyClientZoom.isDown();
        if (toggle && down && !wasDown) latched=!latched;
        wasDown=down;
        boolean active=mc.gui.screen()==null && (toggle?latched:down);
        float target=active?1f/amount:1f;
        long now=System.currentTimeMillis();
        float elapsed=last==0?16:Math.min(100,Math.max(0,now-last));
        last=now;
        if (!ease) shown=target;
        else {
            float blend=1f-(float)Math.exp(-elapsed/50f);
            shown+=(target-shown)*blend;
            if (Math.abs(target-shown)<0.0005f) shown=target;
        }
        return shown;
    }
}
