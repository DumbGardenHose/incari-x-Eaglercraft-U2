package incari.port;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Edit a theme locally or paste a theme code. */
public final class ThemeScreen extends Screen {
    private final Screen parent;
    private final EditBox[] colors=new EditBox[4];
    private EditBox code;
    private int page;
    public ThemeScreen(Screen parent) { this(parent,0); }
    private ThemeScreen(Screen parent,int page) { super(Component.literal("Theme editor")); this.parent=parent; this.page=page; }
    private void button(String text,int x,int y,int w,Button.OnPress action) {
        addRenderableWidget(Button.builder(ClientSettings.text(text),action).bounds(x,y,w,20).build());
    }
    @Override protected void init() {
        int x=width/2-102,y=32;
        ClientTheme.Theme t=ClientTheme.get();
        if (page==0) {
            int[] values={t.accent(),t.text(),t.muted(),t.panel()};
            String[] names={"Accent","Text","Secondary","Panel"};
            for (int i=0;i<4;i++) {
                final int field=i;
                EditBox box=addRenderableWidget(new EditBox(font,x+92,y,78,20,Component.literal(names[i])));
                colors[i]=box; box.setMaxLength(6); box.setValue(String.format(Locale.ROOT,"%06X",values[i]));
                button("Set",x+174,y,30,b -> ClientTheme.change(field,colors[field].getValue().trim()));
                y+=24;
            }
            button("Next preset",x,y,204,b -> { ClientTheme.nextPreset(); refresh(); });
        } else {
            button("Menu opacity: "+t.panelOpacity()+"%",x,y,204,b -> { ClientTheme.cycle(0); refresh(); }); y+=24;
            button("HUD opacity: "+t.hudOpacity()+"%",x,y,204,b -> { ClientTheme.cycle(1); refresh(); }); y+=24;
            button("Corner radius: "+t.radius(),x,y,204,b -> { ClientTheme.cycle(2); refresh(); }); y+=24;
            code=addRenderableWidget(new EditBox(font,x,y,204,20,Component.literal("Theme code")));
            code.setMaxLength(80); code.setValue(ClientTheme.code()); y+=24;
            button("Import code",x,y,204,b -> {
                if (ClientTheme.apply(code.getValue().trim())) { ClientHud.notify("Theme imported"); refresh(); }
                else ClientHud.notify("Invalid theme code");
            });
        }
        button("<",x,height-24,40,b -> minecraft.gui.setScreen(new ThemeScreen(parent,1-page)));
        button(">",x+44,height-24,40,b -> minecraft.gui.setScreen(new ThemeScreen(parent,1-page)));
        button("Back",x+88,height-24,116,b -> onClose());
    }
    private void refresh() { minecraft.gui.setScreen(new ThemeScreen(parent,page)); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Theme editor ("+(page+1)+"/2)",width,12);
        if (page==0) {
            String[] names={"Accent","Text","Secondary","Panel"};
            for (int i=0;i<4;i++) g.text(font,names[i],width/2-102,38+i*24,ClientTheme.opaque(ClientTheme.get().text()));
        }
        super.extractRenderState(g,mx,my,tick);
    }
}
