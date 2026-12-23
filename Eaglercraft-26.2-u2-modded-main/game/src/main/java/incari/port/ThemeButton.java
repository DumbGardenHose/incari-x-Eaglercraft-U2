package incari.port;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A keyboard-navigable button styled with the client's theme. */
public final class ThemeButton extends Button {
    public ThemeButton(int x,int y,int w,int h,Component label,OnPress action) {
        super(x,y,w,h,label,action,DEFAULT_NARRATION);
    }
    @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.Theme t=ClientTheme.get();
        boolean focused=isHoveredOrFocused();
        int bg=focused?ClientTheme.opaque(t.accent()):ClientTheme.panel(false);
        ClientTheme.box(g,getX(),getY(),getWidth(),getHeight(),bg,t.radius());
        Font font=Minecraft.getInstance().font;
        Component label=getMessage();
        if (font.width(label)>getWidth()-8) {
            String shortText=font.plainSubstrByWidth(label.getString(),Math.max(0,getWidth()-14))+"…";
            label=ClientSettings.text(shortText);
        }
        int color=!active?ClientTheme.opaque(t.muted()):focused?0xFF10151D:ClientTheme.opaque(t.text());
        g.centeredText(font,label,getX()+getWidth()/2,getY()+(getHeight()-9)/2,color);
    }
}
