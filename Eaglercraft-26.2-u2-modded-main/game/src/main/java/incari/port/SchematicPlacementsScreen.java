package incari.port;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SchematicPlacementsScreen extends Screen {
    private final Screen parent;
    private EditBox name;
    private String draft="Placement";
    private List<ClientSchematicPlacements.Placement> slots=List.of();
    private String status="Choose a slot to save or restore";
    public SchematicPlacementsScreen(Screen parent) { super(Component.literal("Saved placements")); this.parent=parent; }
    private ThemeButton button(String text,int x,int y,int w,Button.OnPress action,boolean enabled) {
        ThemeButton b=new ThemeButton(x,y,w,20,ClientSettings.text(text),action);
        b.active=enabled; addRenderableWidget(b); return b;
    }
    @Override protected void init() {
        int x=width/2-135,y=48;
        name=addRenderableWidget(new EditBox(font,x,y,270,20,Component.literal("Placement name")));
        name.setMaxLength(24); name.setValue(draft);
        slots=ClientSchematic.placements();
        for (int i=0;i<slots.size();i++) {
            int slot=i, row=78+i*25;
            var p=slots.get(i);
            button(p==null?"Empty "+(i+1):p.name(),x,row,105,b -> {},false);
            button("Save",x+109,row,48,b -> {
                status=ClientSchematic.savePlacement(slot,name.getValue())?"Saved slot "+(slot+1):"Save failed";
                draft=name.getValue(); rebuildWidgets();
            },true);
            ThemeButton load=button("Load",x+161,row,48,b -> {
                status=ClientSchematic.restorePlacement(slot)?"Restored slot "+(slot+1):"Restore failed";
            },p!=null);
            if (p!=null) {
                var pos=p.origin();
                load.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                    pos.getX()+", "+pos.getY()+", "+pos.getZ()+" · "+(p.turns()*90)+"°"+(p.mirrored()?" M":""))));
            }
            button("×",x+213,row,36,b -> {
                status=ClientSchematic.deletePlacement(slot)?"Deleted slot "+(slot+1):"Delete failed";
                draft=name.getValue(); rebuildWidgets();
            },p!=null);
        }
        button("Back",x,height-24,270,b -> onClose(),true);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Saved placements",width,12);
        g.centeredText(font,"File and dimension · check world before loading",width/2,27,0xFFCCCCCC);
        g.centeredText(font,font.plainSubstrByWidth(status,width-16),width/2,height-38,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}
