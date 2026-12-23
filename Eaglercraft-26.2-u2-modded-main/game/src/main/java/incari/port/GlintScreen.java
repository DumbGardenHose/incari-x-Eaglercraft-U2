package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GlintScreen extends Screen {
    private final Screen parent;
    public GlintScreen(Screen parent) { super(Component.literal("Glint color")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102,y=height/2-24;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text("Color: "+ClientGlint.label()),b -> {
            ClientGlint.next(); b.setMessage(ClientSettings.text("Color: "+ClientGlint.label()));
        }));
        addRenderableWidget(new ThemeButton(x,y+28,204,20,ClientSettings.text("Back"),b -> onClose()));
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Glint color",width,Math.max(12,height/2-48));
        super.extractRenderState(g,mx,my,tick);
    }
}
