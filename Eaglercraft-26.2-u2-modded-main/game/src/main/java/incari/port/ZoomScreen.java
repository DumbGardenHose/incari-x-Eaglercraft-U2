package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ZoomScreen extends Screen {
    private final Screen parent;
    public ZoomScreen(Screen parent) { super(Component.literal("Zoom settings")); this.parent=parent; }
    private void button(String label,int y,Button.OnPress action) {
        addRenderableWidget(new ThemeButton(width/2-102,y,204,20,ClientSettings.text(label),action));
    }
    @Override protected void init() {
        int y=height/2-48;
        button("Magnification: "+ClientZoom.amount()+"×",y,b -> {
            ClientZoom.nextAmount(); b.setMessage(ClientSettings.text("Magnification: "+ClientZoom.amount()+"×"));
        });
        button(mode(),y+24,b -> { ClientZoom.toggleModeSetting(); b.setMessage(ClientSettings.text(mode())); });
        button("Ease: "+(ClientZoom.easing()?"On":"Off"),y+48,b -> {
            ClientZoom.toggleEase(); b.setMessage(ClientSettings.text("Ease: "+(ClientZoom.easing()?"On":"Off")));
        });
        button("Back",y+76,b -> onClose());
    }
    private String mode() { return "Key mode: "+(ClientZoom.toggleMode()?"Toggle":"Hold"); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Zoom settings",width,Math.max(12,height/2-68));
        super.extractRenderState(g,mx,my,tick);
    }
}
