package incari.port;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.FileChooserResult;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Import and position a local building guide. */
public final class SchematicScreen extends Screen {
    private final Screen parent;
    private boolean choosing;
    private String status="";
    public SchematicScreen(Screen parent) { super(Component.literal("Schematics")); this.parent=parent; }
    private void button(String text,int x,int y,int w,Button.OnPress action) {
        addRenderableWidget(new ThemeButton(x,y,w,20,ClientSettings.text(text),action));
    }
    @Override protected void init() {
        int x=width/2-102,y=34;
        int column=0;
        for (String ext:new String[]{"litematic","schem","nbt"}) {
            button("."+ext,x+column*69,y,66,b -> { choosing=true; EagRuntime.displayFileChooser(null,ext); }); column++;
        }
        y+=22;
        if (ClientSchematic.loaded()) {
            button("Move to my position",x,y,204,b -> { ClientSchematic.here(minecraft); status="Guide moved"; }); y+=22;
            button("Rotate 90°",x,y,98,b -> ClientSchematic.rotate());
            button("Mirror",x+102,y,102,b -> ClientSchematic.mirror()); y+=22;
            button("Visible: "+(ClientSchematic.visible()?"On":"Off"),x,y,204,b -> {
                ClientSchematic.toggle(); b.setMessage(ClientSettings.text("Visible: "+(ClientSchematic.visible()?"On":"Off")));
            }); y+=22;
            button("Unload",x,y,98,b -> { ClientSchematic.unload(); status=""; rebuildWidgets(); });
            button("Materials",x+102,y,102,b -> minecraft.gui.setScreen(new SchematicMaterialsScreen(this))); y+=22;
            button("Saved placements...",x,y,204,b -> minecraft.gui.setScreen(new SchematicPlacementsScreen(this))); y+=22;
        }
        button("Appearance...",x,y,204,b -> minecraft.gui.setScreen(new GhostSettingsScreen(this)));
        button("Back",x,height-24,204,b -> onClose());
    }
    @Override public void tick() {
        super.tick();
        if (choosing && EagRuntime.fileChooserHasResult()) {
            choosing=false;
            FileChooserResult result=EagRuntime.getFileChooserResult();
            if (result==null) return;
            try {
                ClientSchematic.load(result.fileName,result.fileData,minecraft);
                status="Guide loaded"; rebuildWidgets();
            } catch (Exception e) {
                status=e.getMessage()==null?"Could not read file":e.getMessage();
                if (status.length()>55) status=status.substring(0,55);
            }
        }
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Schematics",width,12);
        String label=status.isEmpty()?ClientSchematic.name():status;
        g.centeredText(font,font.plainSubstrByWidth(label,Math.max(40,width-16)),width/2,24,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
}
