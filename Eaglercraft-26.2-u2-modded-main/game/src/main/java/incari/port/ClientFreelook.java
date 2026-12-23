package incari.port;

import net.minecraft.client.Minecraft;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.Mth;

/** Hold the configured key to rotate the camera independently of the player. */
public final class ClientFreelook {
    private static float yaw,pitch;
    private static Object player;
    private static boolean loaded,toggle,latched,wasDown;
    private ClientFreelook() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.freelook");
            toggle=b!=null && b.length<8 && Boolean.parseBoolean(new String(b,StandardCharsets.UTF_8));
        } catch (RuntimeException ignored) {}
    }
    public static boolean toggleMode() { load(); return toggle; }
    public static void changeMode() {
        load(); toggle=!toggle; latched=wasDown=false; yaw=pitch=0;
        try { EagRuntime.setStorage("incari.port.freelook",Boolean.toString(toggle).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static boolean active(Minecraft mc) {
        load();
        boolean allowed=mc.player!=null && mc.gui.screen()==null && mc.gui.overlay()==null &&
            ClientSettings.on(ClientSettings.Toggle.FREELOOK);
        if (!allowed || player!=mc.player) {
            yaw=pitch=0; latched=wasDown=false; player=mc.player;
        }
        if (!allowed) return false;
        boolean down=mc.options.keyClientFreelook.isDown();
        if (toggle && down && !wasDown) latched=!latched;
        wasDown=down;
        boolean active=toggle?latched:down;
        if (!active) yaw=pitch=0;
        return active;
    }
    public static boolean turn(Minecraft mc,double x,double y) {
        if (!active(mc)) return false;
        yaw=Mth.wrapDegrees(yaw+(float)x*.15F);
        float base=mc.player.getXRot();
        pitch=Mth.clamp(base+pitch+(float)y*.15F,-90F,90F)-base;
        return true;
    }
    public static float yaw(Minecraft mc,float base) { return active(mc)?base+yaw:base; }
    public static float pitch(Minecraft mc,float base) { return active(mc)?Mth.clamp(base+pitch,-90F,90F):base; }
}
