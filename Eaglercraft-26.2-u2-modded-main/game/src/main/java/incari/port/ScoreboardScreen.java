package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ScoreboardScreen extends Screen {
    private final Screen parent;
    private Button scale;
    public ScoreboardScreen(Screen parent) { super(Component.literal("Scoreboard layout")); this.parent=parent; }
    private Button button(String label,int x,int y,int w,Button.OnPress action) {
        return addRenderableWidget(new ThemeButton(x,y,w,20,ClientSettings.text(label),action));
    }
    @Override protected void init() {
        int x=width/2-102,y=height/2-48;
        button("Custom layout: "+(ClientSettings.on(ClientSettings.Toggle.MOVE_SIDEBAR)?"On":"Off"),x,y-24,204,b -> {
            ClientSettings.toggle(ClientSettings.Toggle.MOVE_SIDEBAR);
            b.setMessage(ClientSettings.text("Custom layout: "+(ClientSettings.on(ClientSettings.Toggle.MOVE_SIDEBAR)?"On":"Off")));
        });
        button("←",x,y,66,b -> ClientScoreboard.move(-5,0));
        button("↑",x+69,y,66,b -> ClientScoreboard.move(0,-5));
        button("→",x+138,y,66,b -> ClientScoreboard.move(5,0));
        button("↓",x+69,y+24,66,b -> ClientScoreboard.move(0,5));
        scale=button("Scale: "+ClientScoreboard.scale()+"%",x,y+48,204,b -> {
            ClientScoreboard.resize(); b.setMessage(ClientSettings.text("Scale: "+ClientScoreboard.scale()+"%"));
        });
        button("Reset",x,y+72,98,b -> {
            ClientScoreboard.reset(); scale.setMessage(ClientSettings.text("Scale: 100%"));
        });
        button("Back",x+102,y+72,102,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Scoreboard layout",width,Math.max(12,height/2-68));
        super.extractRenderState(g,mx,my,tick);
    }
}
