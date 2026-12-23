package incari.port;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Manage markers for this world session. */
public final class WaypointScreen extends Screen {
    private final Screen parent;
    private int page;
    private EditBox name;
    public WaypointScreen(Screen parent) { this(parent,0); }
    private WaypointScreen(Screen parent,int page) { super(Component.literal("Waypoints")); this.parent=parent; this.page=page; }
    @Override protected void init() {
        int x=width/2-102, y=32;
        name=addRenderableWidget(new EditBox(font,x,y,140,20,Component.literal("Waypoint name")));
        name.setMaxLength(32);
        addRenderableWidget(Button.builder(Component.literal("Add"),b -> {
            if (!name.getValue().trim().isEmpty()) {
                ClientWaypoints.add(minecraft,name.getValue());
                minecraft.gui.setScreen(new WaypointScreen(parent,0));
            }
        }).bounds(x+144,y,60,20).build());
        int controlsY=y+22;
        addRenderableWidget(Button.builder(Component.literal("Color"),b -> {
            ClientWaypoints.nextColor(); b.setMessage(Component.literal("Color").withStyle(s -> s.withColor(ClientWaypoints.color())));
        }).bounds(x,controlsY,64,20).build()).setMessage(Component.literal("Color").withStyle(s -> s.withColor(ClientWaypoints.color())));
        for (int i=0;i<2;i++) {
            ClientSettings.Toggle t=i==0?ClientSettings.Toggle.WAYPOINT_LABELS:ClientSettings.Toggle.WAYPOINT_BEAMS;
            String label=i==0?"Labels":"Beams";
            addRenderableWidget(Button.builder(Component.literal(label+": "+(ClientSettings.on(t)?"On":"Off")),b -> {
                ClientSettings.toggle(t); b.setMessage(Component.literal(label+": "+(ClientSettings.on(t)?"On":"Off")));
            }).bounds(x+68+i*68,controlsY,66,20).build());
        }
        y+=22;
        List<ClientWaypoints.Marker> list=ClientWaypoints.list(minecraft);
        int count=Math.max(1,Math.min(5,(height-122)/22));
        int pages=Math.max(1,(list.size()+count-1)/count);
        page=Math.min(page,pages-1);
        for (int i=page*count;i<Math.min(list.size(),(page+1)*count);i++) {
            ClientWaypoints.Marker m=list.get(i);
            y+=22;
            String label=m.name()+" ("+m.x()+", "+m.y()+", "+m.z()+")";
            if (font.width(label)>158) label=font.plainSubstrByWidth(label,150)+"…";
            addRenderableWidget(Button.builder(Component.literal(label),b ->
                minecraft.gui.setScreen(new WaypointEditScreen(this,m))).bounds(x,y,164,20).build());
            addRenderableWidget(Button.builder(Component.literal("×"),b -> {
                ClientWaypoints.remove(minecraft,m);
                minecraft.gui.setScreen(new WaypointScreen(parent,page));
            }).bounds(x+168,y,36,20).build());
        }
        int bottom=height-25, current=page;
        addRenderableWidget(Button.builder(Component.literal("<"),b -> minecraft.gui.setScreen(new WaypointScreen(parent,Math.max(0,current-1)))).bounds(x,bottom,40,20).build()).active=page>0;
        addRenderableWidget(Button.builder(Component.literal(">"),b -> minecraft.gui.setScreen(new WaypointScreen(parent,Math.min(pages-1,current+1)))).bounds(x+44,bottom,40,20).build()).active=page<pages-1;
        addRenderableWidget(Button.builder(Component.literal("Back"),b -> onClose()).bounds(x+88,bottom,116,20).build());
    }
    public void refresh() { rebuildWidgets(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        g.centeredText(font,title,width/2,14,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
}
