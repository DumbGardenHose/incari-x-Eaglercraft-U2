package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static incari.port.ClientSettings.Toggle.*;

/** Additional controls for the client-side renderer. */
public final class VisualDetailsScreen extends Screen {
    private final Screen parent;
    public VisualDetailsScreen(Screen parent) { super(Component.literal("Visual details")); this.parent=parent; }
    private void button(String text,int x,int y,Button.OnPress action) {
        addRenderableWidget(Button.builder(ClientSettings.text(text),action).bounds(x,y,204,20).build());
    }
    @Override protected void init() {
        int x=width/2-102,y=Math.max(28,(height-180)/2);
        for (ClientSettings.Toggle t:new ClientSettings.Toggle[]{BLOCK_OUTLINE,SKY_TINT,HIDE_PARTICLES,CONTAINER_PREVIEW}) {
            button(t.label+": "+(ClientSettings.on(t)?"On":"Off"),x,y,b -> {
                ClientSettings.toggle(t);
                b.setMessage(ClientSettings.text(t.label+": "+(ClientSettings.on(t)?"On":"Off")));
            }); y+=22;
        }
        button("Outline width: "+ClientVisuals.width(),x,y,b -> {
            ClientVisuals.nextWidth(); b.setMessage(ClientSettings.text("Outline width: "+ClientVisuals.width()));
        }); y+=22;
        button("Outline opacity: "+ClientVisuals.opacity()+"%",x,y,b -> {
            ClientVisuals.nextOpacity(); b.setMessage(ClientSettings.text("Outline opacity: "+ClientVisuals.opacity()+"%"));
        }); y+=22;
        button("Sky tint strength: "+ClientVisuals.skyMix()+"%",x,y,b -> {
            ClientVisuals.nextSkyMix(); b.setMessage(ClientSettings.text("Sky tint strength: "+ClientVisuals.skyMix()+"%"));
        }); y+=26;
        button("Zoom settings...",x,y,b -> minecraft.gui.setScreen(new ZoomScreen(this))); y+=22;
        button("Back",x,y,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Visual details",width,12);
        super.extractRenderState(g,mx,my,tick);
    }
}
