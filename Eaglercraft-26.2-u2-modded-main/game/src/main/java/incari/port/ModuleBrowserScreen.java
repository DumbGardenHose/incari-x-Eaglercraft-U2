package incari.port;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static incari.port.ClientSettings.Toggle.*;

/** Searchable list of the modules available in this port. */
public final class ModuleBrowserScreen extends Screen {
    private final Screen parent;
    private final List<Button> rows=new ArrayList<>();
    private EditBox search;
    private Button previous,next,categoryButton;
    private int page,category,pages;
    private static final String[] CATEGORIES={"All","HUD","Visuals","Interface"};
    private static final ClientSettings.Toggle[] MODULES={
        FPS,COORDINATES,DIRECTION,CLOCK,EFFECTS,KEYS,ARMOR,MINIMAP,SATURATION,CPS,
        CROSSHAIR,ZOOM,FREELOOK,WEATHER,MOTION_BLUR,GLINT_COLOR,FULLBRIGHT,NO_FOG,NO_HURT,LOW_FIRE,BLOCK_OUTLINE,SKY_TINT,HIDE_PARTICLES,CONTAINER_PREVIEW,
        CLEAR_CHAT,HIDE_SIDEBAR,MOVE_SIDEBAR,PANELS,RIGHT
    };
    public ModuleBrowserScreen(Screen parent) { super(Component.literal("Modules")); this.parent=parent; }
    private static int category(ClientSettings.Toggle t) {
        return switch(t) {
            case FPS,COORDINATES,DIRECTION,CLOCK,EFFECTS,KEYS,ARMOR,MINIMAP,SATURATION,CPS -> 1;
            case CLEAR_CHAT,HIDE_SIDEBAR,MOVE_SIDEBAR,PANELS,RIGHT -> 3;
            default -> 2;
        };
    }
    private Button button(String text,int x,int y,int w,Button.OnPress action) {
        return addRenderableWidget(new ThemeButton(x,y,w,20,ClientSettings.text(text),action));
    }
    @Override protected void init() {
        int x=width/2-122;
        search=addRenderableWidget(new EditBox(font,x,30,156,20,Component.literal("Search modules")));
        search.setMaxLength(50); search.setHint(Component.literal("Search modules"));
        categoryButton=button(CATEGORIES[category],x+160,30,84,b -> {
            category=(category+1)%CATEGORIES.length; page=0;
            b.setMessage(ClientSettings.text(CATEGORIES[category])); refreshRows();
        });
        previous=button("<",x,height-25,42,b -> { if (page>0) { page--; refreshRows(); } });
        next=button(">",x+46,height-25,42,b -> { if (page+1<pages) { page++; refreshRows(); } });
        button("Back",x+92,height-25,152,b -> onClose());
        search.setResponder(s -> { page=0; refreshRows(); });
        refreshRows();
    }
    private void refreshRows() {
        for (Button b:rows) removeWidget(b);
        rows.clear();
        String query=search.getValue().trim().toLowerCase(Locale.ROOT);
        List<ClientSettings.Toggle> matches=new ArrayList<>();
        for (ClientSettings.Toggle t:MODULES) {
            if ((category==0 || category(t)==category) &&
                (t.label.toLowerCase(Locale.ROOT).contains(query) || CATEGORIES[category(t)].toLowerCase(Locale.ROOT).contains(query))) matches.add(t);
        }
        int count=Math.max(1,(height-91)/22);
        pages=Math.max(1,(matches.size()+count-1)/count);
        page=Math.min(page,pages-1);
        int x=width/2-122,y=56;
        for (int i=page*count;i<Math.min(matches.size(),(page+1)*count);i++) {
            ClientSettings.Toggle t=matches.get(i);
            Button toggle=button(label(t),x,y,210,b -> {
                ClientSettings.toggle(t); b.setMessage(ClientSettings.text(label(t)));
                ClientHud.notify(t.label+(ClientSettings.on(t)?" enabled":" disabled"));
            });
            rows.add(toggle);
            rows.add(button("…",x+214,y,30,b -> minecraft.gui.setScreen(new ModuleDetailScreen(this,t))));
            y+=22;
        }
        previous.active=page>0; next.active=page+1<pages;
    }
    private String label(ClientSettings.Toggle t) { return t.label+"   "+(ClientSettings.on(t)?"On":"Off"); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Modules"+(pages>1?" · "+(page+1)+"/"+pages:""),width,10);
        super.extractRenderState(g,mx,my,tick);
    }
}
