package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MotionBlurScreen extends Screen {
    private static boolean loaded;
    private static int strength=40;
    private final Screen parent;
    public MotionBlurScreen(Screen parent) { super(Component.literal("Motion blur")); this.parent=parent; }
    public static int strength() {
        if (!loaded) {
            loaded=true;
            try {
                byte[] data=EagRuntime.getStorage("incari.port.motionblur");
                if (data!=null && data.length<4)
                    strength=Math.max(10,Math.min(70,Integer.parseInt(new String(data,StandardCharsets.UTF_8))));
            } catch (RuntimeException ignored) {}
        }
        return strength;
    }
    private static void next() {
        strength=strength()>=70?10:strength+10;
        try { EagRuntime.setStorage("incari.port.motionblur",Integer.toString(strength).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    @Override protected void init() {
        int x=width/2-102,y=height/2-24;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text("Strength: "+strength()+"%"),b -> {
            next(); b.setMessage(ClientSettings.text("Strength: "+strength()+"%"));
        }));
        addRenderableWidget(new ThemeButton(x,y+26,204,20,ClientSettings.text("Back"),b -> onClose()));
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Motion blur",width,Math.max(12,height/2-50));
        super.extractRenderState(g,mx,my,tick);
    }
}
