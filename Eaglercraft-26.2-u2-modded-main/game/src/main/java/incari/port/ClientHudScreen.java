package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static incari.port.ClientSettings.Toggle.*;

/** Client settings, split into pages to fit small browser windows. */
public final class ClientHudScreen extends Screen {
    private final Screen parent;
    private final int page;
    private static final ClientSettings.Toggle[][] PAGES = {
        {FPS, COORDINATES, DIRECTION, CLOCK, EFFECTS, KEYS, ARMOR, MINIMAP},
        {CROSSHAIR, CLEAR_CHAT, ZOOM, FULLBRIGHT, NO_FOG, NO_HURT, LOW_FIRE, HIDE_SIDEBAR}
    };
    public ClientHudScreen() { this(null,0); }
    public ClientHudScreen(Screen parent) { this(parent,0); }
    ClientHudScreen(Screen parent,int page) {
        super(Component.literal("Client settings")); this.parent=parent; this.page=page;
    }
    private void button(String label,int x,int y,int width,Button.OnPress action) {
        addRenderableWidget(new ThemeButton(x,y,width,20,ClientSettings.text(label),action));
    }
    @Override protected void init() {
        int x=width/2-102, y=Math.max(24,(height-210)/2);
        if (page<2) {
            for (ClientSettings.Toggle t:PAGES[page]) {
                button(t.label+": "+(ClientSettings.on(t)?"On":"Off"),x,y,204,b -> {
                    ClientSettings.toggle(t);
                    b.setMessage(ClientSettings.text(t.label+": "+(ClientSettings.on(t)?"On":"Off")));
                    ClientHud.notify(t.label+(ClientSettings.on(t)?" enabled":" disabled"));
                });
                y+=22;
            }
        } else if (page==2) {
            button("Font: "+ClientSettings.face().label,x,y,204,b -> { ClientSettings.nextFace(); b.setMessage(ClientSettings.text("Font: "+ClientSettings.face().label)); }); y+=22;
            button("Accent color",x,y,204,b -> ClientSettings.nextColor()); y+=22;
            button("Crosshair: "+ClientSettings.crosshair(),x,y,204,b -> { ClientSettings.nextCrosshair(); b.setMessage(ClientSettings.text("Crosshair: "+ClientSettings.crosshair())); }); y+=22;
            button("Crosshair size: "+ClientSettings.size(),x,y,204,b -> { ClientSettings.nextSize(); b.setMessage(ClientSettings.text("Crosshair size: "+ClientSettings.size())); }); y+=22;
            for (ClientSettings.Toggle t:new ClientSettings.Toggle[]{PANELS,RIGHT}) {
                button(t.label+": "+(ClientSettings.on(t)?"On":"Off"),x,y,204,b -> {
                    ClientSettings.toggle(t);
                    b.setMessage(ClientSettings.text(t.label+": "+(ClientSettings.on(t)?"On":"Off")));
                });
                y+=22;
            }
            boolean available=ClientOldTextures.available(minecraft);
            ThemeButton oldTextures=new ThemeButton(x,y,204,20,ClientSettings.text(ClientOldTextures.label(minecraft)),b -> {
                ClientOldTextures.toggle(minecraft); rebuildWidgets();
            });
            oldTextures.active=available; addRenderableWidget(oldTextures);
            y+=22;
            button("Movement keys...",x,y,204,b -> minecraft.gui.setScreen(new MovementKeysScreen(this)));
        } else {
            button("Modules...",x,y,204,b -> minecraft.gui.setScreen(new ModuleBrowserScreen(this))); y+=22;
            button("HUD editor...",x,y,204,b -> minecraft.gui.setScreen(new HudEditorScreen(this))); y+=22;
            button("Waypoints...",x,y,204,b -> minecraft.gui.setScreen(new WaypointScreen(this))); y+=22;
            button("Theme editor...",x,y,204,b -> minecraft.gui.setScreen(new ThemeScreen(this))); y+=22;
            button("Visual details...",x,y,204,b -> minecraft.gui.setScreen(new VisualDetailsScreen(this))); y+=22;
            button("Profiles...",x,y,98,b -> minecraft.gui.setScreen(new ProfileScreen(this)));
            button("Scoreboard...",x+102,y,102,b -> minecraft.gui.setScreen(new ScoreboardScreen(this))); y+=22;
            button("Chat tools...",x,y,204,b -> minecraft.gui.setScreen(new ChatToolsScreen(this))); y+=22;
            button("Schematics...",x,y,98,b -> minecraft.gui.setScreen(new SchematicScreen(this)));
            button("Performance...",x+102,y,102,b -> minecraft.gui.setScreen(new PerformanceScreen(this)));
        }
        int bottom=Math.min(height-24,Math.max(24,(height-210)/2)+180);
        button("<",x,bottom,40,b -> minecraft.gui.setScreen(new ClientHudScreen(parent,(page+3)%4)));
        button(">",x+44,bottom,40,b -> minecraft.gui.setScreen(new ClientHudScreen(parent,(page+1)%4)));
        button("Done",x+88,bottom,116,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        String name=switch(page) { case 0 -> "HUD"; case 1 -> "Visuals"; case 2 -> "Appearance"; default -> "Tools"; };
        ClientTheme.header(g,font,"Client settings · "+name+" ("+(page+1)+"/4)",width,Math.max(10,(height-210)/2-14));
        super.extractRenderState(g,mx,my,tick);
    }
}
