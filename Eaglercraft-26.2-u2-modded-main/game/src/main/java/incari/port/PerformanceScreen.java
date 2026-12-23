package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PerformanceScreen extends Screen {
    private final Screen parent;
    public PerformanceScreen(Screen parent) { super(Component.literal("Renderer performance")); this.parent=parent; }
    private String label(String name,boolean on) { return name+": "+(on?"On":"Off"); }
    @Override protected void init() {
        int x=width/2-102,y=height/2-36;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text(label("Terrain cache",ClientPerformance.terrainCache())),b -> {
            ClientPerformance.toggleTerrainCache(); b.setMessage(ClientSettings.text(label("Terrain cache",ClientPerformance.terrainCache())));
        }));
        addRenderableWidget(new ThemeButton(x,y+24,204,20,ClientSettings.text(label("Radix sorting",ClientPerformance.radix())),b -> {
            ClientPerformance.toggleRadix(); b.setMessage(ClientSettings.text(label("Radix sorting",ClientPerformance.radix())));
        }));
        addRenderableWidget(new ThemeButton(x,y+48,204,20,ClientSettings.text(label("Particle instances",ClientPerformance.particleInstances())),b -> {
            ClientPerformance.toggleParticleInstances();
            b.setMessage(ClientSettings.text(label("Particle instances",ClientPerformance.particleInstances())));
        }));
        addRenderableWidget(new ThemeButton(x,y+76,204,20,ClientSettings.text("Back"),b -> onClose()));
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Renderer performance",width,Math.max(12,height/2-60));
        super.extractRenderState(g,mx,my,tick);
    }
}
