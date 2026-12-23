package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Three local settings snapshots. Saving replaces the selected slot. */
public final class ProfileScreen extends Screen {
    private final Screen parent;
    public ProfileScreen(Screen parent) { super(Component.literal("Client profiles")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102, y=Math.max(28,height/2-48);
        for (int i=0;i<3;i++) {
            final int slot=i;
            Button load=addRenderableWidget(Button.builder(Component.literal("Load "+(i+1)),b -> {
                if (ClientSettings.loadProfile(slot)) {
                    ClientHud.notify("Profile "+(slot+1)+" loaded");
                    onClose();
                }
            }).bounds(x,y,98,20).build());
            load.active=ClientSettings.hasProfile(i);
            addRenderableWidget(Button.builder(Component.literal("Save "+(i+1)),b -> {
                if (ClientSettings.hasProfile(slot) && !b.getMessage().getString().startsWith("Confirm")) {
                    b.setMessage(Component.literal("Confirm "+(slot+1))); return;
                }
                ClientSettings.saveProfile(slot);
                ClientHud.notify("Profile "+(slot+1)+" saved");
                minecraft.gui.setScreen(new ProfileScreen(parent));
            }).bounds(x+102,y,102,20).build());
            y+=24;
        }
        addRenderableWidget(Button.builder(Component.literal("Back"),b -> onClose()).bounds(x,y+4,204,20).build());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        g.centeredText(font,title,width/2,Math.max(12,height/2-65),0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
}
