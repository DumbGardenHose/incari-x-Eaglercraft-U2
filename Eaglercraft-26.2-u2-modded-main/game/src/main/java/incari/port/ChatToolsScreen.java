package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ChatToolsScreen extends Screen {
    private final Screen parent;
    public ChatToolsScreen(Screen parent) { super(Component.literal("Chat tools")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102,y=height/2-58;
        var chat=Button.builder(Component.literal("Server chat..."),b -> minecraft.gui.setScreen(
            new net.minecraft.client.gui.screens.ChatScreen("",false))).bounds(x,y,204,20).build();
        chat.active=minecraft.player!=null && minecraft.computeChatAbilities().canSendMessages();
        addRenderableWidget(chat); y+=24;
        var history=Button.builder(Component.literal("Server chat history..."),b ->
            minecraft.gui.setScreen(new ServerChatHistoryScreen(this))).bounds(x,y,204,20).build();
        history.active=minecraft.level!=null; addRenderableWidget(history); y+=24;
        addRenderableWidget(Button.builder(Component.literal("Client message..."),b -> minecraft.gui.setScreen(new MessageScreen(this))).bounds(x,y,204,20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear local chat"),b -> {
            minecraft.gui.hud.getChat().clearMessages(false); ClientHud.notify("Local chat cleared"); onClose();
        }).bounds(x,y+24,204,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b -> onClose()).bounds(x,y+48,204,20).build());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        g.centeredText(font,title,width/2,height/2-76,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
}
