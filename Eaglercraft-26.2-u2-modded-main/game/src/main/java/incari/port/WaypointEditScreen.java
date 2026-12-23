package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Edit a session waypoint's position and color. */
public final class WaypointEditScreen extends Screen {
    private final Screen parent;
    private final ClientWaypoints.Marker marker;
    private int color;
    private EditBox name,x,z,y;
    private String error="";
    public WaypointEditScreen(Screen parent,ClientWaypoints.Marker marker) {
        super(Component.literal("Edit waypoint")); this.parent=parent; this.marker=marker; color=marker.color();
    }
    private EditBox field(String label,String value,int x,int y,int width) {
        EditBox box=addRenderableWidget(new EditBox(font,x,y,width,20,Component.literal(label)));
        box.setMaxLength(label.equals("Name")?32:12); box.setValue(value); return box;
    }
    @Override protected void init() {
        int left=width/2-102, top=Math.max(30,height/2-74);
        name=field("Name",marker.name(),left,top,204);
        x=field("X",Integer.toString(marker.x()),left,top+24,64);
        y=field("Y",Integer.toString(marker.y()),left+70,top+24,64);
        z=field("Z",Integer.toString(marker.z()),left+140,top+24,64);
        addRenderableWidget(Button.builder(Component.literal("Color").withStyle(s -> s.withColor(color)),b -> {
            color=ClientWaypoints.nextMarkerColor(color);
            b.setMessage(Component.literal("Color").withStyle(s -> s.withColor(color)));
        }).bounds(left,top+48,204,20).build());
        addRenderableWidget(Button.builder(Component.literal("Save"),b -> {
            try {
                if (ClientWaypoints.update(minecraft,marker,name.getValue(),Integer.parseInt(x.getValue()),
                    Integer.parseInt(y.getValue()),Integer.parseInt(z.getValue()),color)) onClose();
                else error="Check the name and coordinates";
            } catch (NumberFormatException e) { error="Enter valid coordinates"; }
        }).bounds(left,top+72,98,20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"),b -> onClose()).bounds(left+106,top+72,98,20).build());
    }
    @Override public void onClose() {
        if (parent instanceof WaypointScreen screen) screen.refresh();
        minecraft.gui.setScreen(parent);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Edit waypoint",width,Math.max(10,height/2-96));
        if (!error.isEmpty()) g.centeredText(font,error,width/2,Math.max(12,height/2+28),0xFFFF7777);
        super.extractRenderState(g,mx,my,tick);
    }
}
