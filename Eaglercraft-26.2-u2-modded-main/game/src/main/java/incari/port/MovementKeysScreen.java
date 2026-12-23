package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Access to the game's persistent sprint and sneak key modes. */
public final class MovementKeysScreen extends Screen {
    private final Screen parent;
    public MovementKeysScreen(Screen parent) { super(Component.literal("Movement keys")); this.parent=parent; }
    private String mode(boolean toggle) { return toggle?"Toggle":"Hold"; }
    private void button(String label,int y,Button.OnPress action) {
        addRenderableWidget(new ThemeButton(width/2-102,y,204,20,ClientSettings.text(label),action));
    }
    @Override protected void init() {
        int y=height/2-36;
        button("Sprint: "+mode(minecraft.options.toggleSprint().get()),y,b -> {
            var option=minecraft.options.toggleSprint(); option.set(!option.get()); minecraft.options.save();
            b.setMessage(ClientSettings.text("Sprint: "+mode(option.get())));
        });
        button("Sneak: "+mode(minecraft.options.toggleCrouch().get()),y+24,b -> {
            var option=minecraft.options.toggleCrouch(); option.set(!option.get()); minecraft.options.save();
            b.setMessage(ClientSettings.text("Sneak: "+mode(option.get())));
        });
        button("Back",y+52,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Movement keys",width,Math.max(12,height/2-60));
        super.extractRenderState(g,mx,my,tick);
    }
}
