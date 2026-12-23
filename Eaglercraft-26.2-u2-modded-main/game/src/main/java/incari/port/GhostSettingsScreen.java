package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GhostSettingsScreen extends Screen {
    private final Screen parent;
    public GhostSettingsScreen(Screen parent) { super(Component.literal("Ghost appearance")); this.parent=parent; }
    private void button(String text,int y,Button.OnPress action) {
        addRenderableWidget(new ThemeButton(width/2-102,y,204,20,ClientSettings.text(text),action));
    }
    @Override protected void init() {
        int y=height/2-36;
        button("Opacity: "+ClientGhostSettings.opacity()+"%",y,b -> {
            ClientGhostSettings.nextOpacity(); b.setMessage(ClientSettings.text("Opacity: "+ClientGhostSettings.opacity()+"%"));
        });
        button("Outlines: "+(ClientGhostSettings.outlines()?"On":"Off"),y+24,b -> {
            ClientGhostSettings.toggleOutlines(); b.setMessage(ClientSettings.text("Outlines: "+(ClientGhostSettings.outlines()?"On":"Off")));
        });
        button("Back",y+52,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Ghost appearance",width,Math.max(12,height/2-60));
        super.extractRenderState(g,mx,my,tick);
    }
}
