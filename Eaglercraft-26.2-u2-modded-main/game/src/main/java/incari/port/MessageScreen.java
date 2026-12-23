package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Compose a local client message. It is never transmitted. */
public final class MessageScreen extends Screen {
    private final Screen parent;
    private EditBox input;
    public MessageScreen(Screen parent) { super(Component.literal("Local client message")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102, y=height/2-25;
        input=addRenderableWidget(new EditBox(font,x,y,204,20,Component.literal("Message")));
        input.setMaxLength(160);
        addRenderableWidget(Button.builder(Component.literal("Show locally"),b -> {
            if (!input.getValue().trim().isEmpty()) ClientHud.message(input.getValue().trim());
            onClose();
        }).bounds(x,y+25,100,20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"),b -> onClose()).bounds(x+104,y+25,100,20).build());
        setInitialFocus(input);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        g.centeredText(font,title,width/2,height/2-43,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
}
