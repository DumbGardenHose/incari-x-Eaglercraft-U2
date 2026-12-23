package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MinimapScreen extends Screen {
    private final Screen parent;
    public MinimapScreen(Screen parent) { super(Component.literal("Minimap")); this.parent=parent; }
    private String zoom() { return "Blocks across: "+(32*ClientMinimap.step()); }
    private String size() { return "Display size: "+ClientMinimap.pixels(); }
    @Override protected void init() {
        int x=width/2-102,y=height/2-36;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text(zoom()),b -> {
            ClientMinimap.nextZoom(); b.setMessage(ClientSettings.text(zoom()));
        }));
        addRenderableWidget(new ThemeButton(x,y+24,204,20,ClientSettings.text(size()),b -> {
            ClientMinimap.nextSize(); b.setMessage(ClientSettings.text(size()));
        }));
        addRenderableWidget(new ThemeButton(x,y+52,204,20,ClientSettings.text("Back"),b -> onClose()));
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Minimap",width,Math.max(12,height/2-58));
        super.extractRenderState(g,mx,my,tick);
    }
}
