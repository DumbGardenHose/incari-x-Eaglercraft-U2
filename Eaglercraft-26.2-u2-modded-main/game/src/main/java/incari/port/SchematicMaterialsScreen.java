package incari.port;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Paginated material estimates, including the player's carried quantities. */
public final class SchematicMaterialsScreen extends Screen {
    private final Screen parent;
    private int page;
    public SchematicMaterialsScreen(Screen parent) { super(Component.literal("Schematic materials")); this.parent=parent; }
    private Button button(String text,int x,int y,int w,Button.OnPress action) {
        return addRenderableWidget(new ThemeButton(x,y,w,20,ClientSettings.text(text),action));
    }
    private int rowsPerPage() { return Math.max(1,(height-86)/20); }
    @Override protected void init() {
        int pages=Math.max(1,(ClientSchematicMaterials.rows().size()+rowsPerPage()-1)/rowsPerPage());
        page=Math.max(0,Math.min(page,pages-1));
        int x=width/2-102,y=height-24;
        button("<",x,y,40,b -> { page--; rebuildWidgets(); }).active=page>0;
        button(">",x+44,y,40,b -> { page++; rebuildWidgets(); }).active=page<pages-1;
        button("Back",x+88,y,116,b -> onClose());
    }
    @Override public void tick() {
        super.tick();
        ClientSchematic.scanMaterials(minecraft);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Schematic materials",width,12);
        List<ClientSchematicMaterials.Row> rows=ClientSchematicMaterials.rows();
        int per=rowsPerPage(),pages=Math.max(1,(rows.size()+per-1)/per);
        String progress=ClientSchematic.materialComplete()
            ? "Unverified: "+ClientSchematic.materialUnavailable()
            : "Scanning "+ClientSchematic.materialProgress()+"/"+ClientSchematic.materialVolume();
        g.centeredText(font,progress+" · "+(page+1)+"/"+pages,width/2,24,0xFFCCCCCC);
        g.centeredText(font,"Left / total / carried",width/2,34,0xFFCCCCCC);
        if (rows.isEmpty()) g.centeredText(font,"No placeable items",width/2,44,0xFFFFFFFF);
        for (int i=page*per;i<Math.min(rows.size(),(page+1)*per);i++) {
            ClientSchematicMaterials.Row row=rows.get(i);
            int y=46+(i%per)*20,x=width/2-142;
            ItemStack stack=new ItemStack(row.item());
            g.item(stack,x,y);
            String name=font.plainSubstrByWidth(stack.getHoverName().getString(),125);
            g.text(font,name,x+21,y+4,0xFFFFFFFF);
            int carried=minecraft.player==null?0:ClientSchematicMaterials.carried(minecraft.player.getInventory(),row.item());
            int left=ClientSchematicMaterials.remaining(row.item());
            String count=left+" / "+row.total()+" / "+carried;
            g.text(font,count,x+284-font.width(count),y+4,carried>=left?0xFF72D5A1:0xFFFFBA65);
        }
        super.extractRenderState(g,mx,my,tick);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}
