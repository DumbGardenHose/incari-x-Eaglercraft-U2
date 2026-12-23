package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FreelookScreen extends Screen {
    private final Screen parent;
    public FreelookScreen(Screen parent) { super(Component.literal("Freelook")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102,y=height/2-36;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text("Key mode: "+(ClientFreelook.toggleMode()?"Toggle":"Hold")),b -> {
            ClientFreelook.changeMode();
            b.setMessage(ClientSettings.text("Key mode: "+(ClientFreelook.toggleMode()?"Toggle":"Hold")));
        }));
        y+=24;
        addRenderableWidget(Button.builder(Component.literal("Open key bindings"),b -> {
            minecraft.gui.setScreen(new net.minecraft.client.gui.screens.options.controls.ControlsScreen(this,minecraft.options));
        }).bounds(x,y,204,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b -> onClose()).bounds(x,y+28,204,20).build());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Freelook",width,Math.max(12,height/2-48));
        super.extractRenderState(g,mx,my,tick);
    }
}
