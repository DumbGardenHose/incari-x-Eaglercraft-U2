package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag visible HUD elements to position them. Positions are saved on release. */
public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging=-1;
    private double offsetX,offsetY;
    public HudEditorScreen(Screen parent) { super(Component.literal("HUD editor")); this.parent=parent; }
    @Override protected void init() {
        addRenderableWidget(new ThemeButton(width/2-70,24,140,20,ClientSettings.text("HUD scale: "+ClientHudLayout.percent()+"%"),b -> {
            ClientHudLayout.next();
            b.setMessage(ClientSettings.text("HUD scale: "+ClientHudLayout.percent()+"%"));
        }));
        addRenderableWidget(Button.builder(Component.literal("Reset"),b -> { ClientSettings.resetLayout(); ClientHudLayout.reset(); rebuildWidgets(); })
            .bounds(width/2-102,height-24,98,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b -> onClose())
            .bounds(width/2+4,height-24,98,20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientHud.extract(g);
        for (int i=0;i<10;i++) {
            int[] b=ClientHud.bounds(i);
            if (b[2]>0) g.outline(b[0]-1,b[1]-1,b[2]+2,b[3]+2,i==dragging?0xFFFFFF55:0xFF68B5FF);
        }
        g.centeredText(font,"Drag HUD elements to move them",width/2,height-38,0xFFFFFFFF);
        super.extractRenderState(g,mx,my,tick);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick) {
        if (e.button()==0) for (int i=9;i>=0;i--) {
            int[] b=ClientHud.bounds(i);
            if (b[2]>0 && e.x()>=b[0] && e.x()<b[0]+b[2] && e.y()>=b[1] && e.y()<b[1]+b[3]) {
                dragging=i; offsetX=e.x()-b[0]; offsetY=e.y()-b[1]; return true;
            }
        }
        return super.mouseClicked(e,doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy) {
        if (dragging>=0) {
            int[] b=ClientHud.bounds(dragging);
            int x=Math.max(0,Math.min(width-b[2],(int)(e.x()-offsetX)));
            int y=Math.max(0,Math.min(height-b[3],(int)(e.y()-offsetY)));
            ClientSettings.move(dragging,x,y,width,height,false); return true;
        }
        return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if (dragging>=0) { dragging=-1; ClientSettings.saveLayout(); return true; }
        return super.mouseReleased(e);
    }
    @Override public void onClose() { if (dragging>=0) ClientSettings.saveLayout(); minecraft.gui.setScreen(parent); }
}
