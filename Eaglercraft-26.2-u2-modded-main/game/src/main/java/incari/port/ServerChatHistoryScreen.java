package incari.port;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Search the server messages already held by Minecraft's chat history. */
public final class ServerChatHistoryScreen extends Screen {
    private final Screen parent;
    private EditBox search;
    private List<GuiMessage> snapshot=List.of();
    private final List<GuiMessage> filtered=new ArrayList<>();
    private int page;
    private Button previous,next;
    public ServerChatHistoryScreen(Screen parent) { super(Component.literal("Server chat history")); this.parent=parent; }
    private Button button(String label,int x,int y,int w,Button.OnPress action) {
        return addRenderableWidget(new ThemeButton(x,y,w,20,ClientSettings.text(label),action));
    }
    private int perPage() { return Math.max(1,(height-105)/36); }
    private int pages() { return Math.max(1,(filtered.size()+perPage()-1)/perPage()); }
    private void refresh() {
        snapshot=minecraft.gui.hud.getChat().serverChatSnapshot();
        filter();
    }
    private void filter() {
        String query=search==null?"":search.getValue().trim().toLowerCase(Locale.ROOT);
        filtered.clear();
        for (GuiMessage m:snapshot)
            if (m.content().getString().toLowerCase(Locale.ROOT).contains(query)) filtered.add(m);
        page=0; updateButtons();
    }
    private void updateButtons() {
        if (previous!=null) previous.active=page>0;
        if (next!=null) next.active=page+1<pages();
    }
    @Override protected void init() {
        int x=width/2-130;
        search=addRenderableWidget(new EditBox(font,x,32,260,20,Component.literal("Search chat")));
        search.setMaxLength(80); search.setResponder(s -> filter());
        previous=button("<",x,height-24,36,b -> { page=Math.max(0,page-1); updateButtons(); });
        next=button(">",x+40,height-24,36,b -> { page=Math.min(pages()-1,page+1); updateButtons(); });
        button("Refresh",x+80,height-24,64,b -> refresh());
        Button compose=button("Chat",x+148,height-24,52,b -> minecraft.gui.setScreen(new ChatScreen("",false)));
        compose.active=minecraft.player!=null && minecraft.computeChatAbilities().canSendMessages();
        button("Back",x+204,height-24,56,b -> onClose());
        refresh();
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Server chat history",width,12);
        int x=width/2-130;
        if (filtered.isEmpty()) g.centeredText(font,"No matching messages",width/2,68,0xFFCCCCCC);
        for (int i=page*perPage();i<Math.min(filtered.size(),(page+1)*perPage());i++) {
            GuiMessage msg=filtered.get(i);
            int y=59+(i%perPage())*36;
            List<FormattedCharSequence> lines=font.split(msg.content(),254);
            for (int j=0;j<Math.min(3,lines.size());j++)
                g.text(font,lines.get(j),x+3,y+j*10,0xFFFFFFFF);
        }
        g.centeredText(font,(page+1)+"/"+pages(),width/2,height-36,0xFFCCCCCC);
        super.extractRenderState(g,mx,my,tick);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}
