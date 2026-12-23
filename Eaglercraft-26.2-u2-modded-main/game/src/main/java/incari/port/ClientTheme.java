package incari.port;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Colors and geometry for the client UI. Theme codes contain only display preferences. */
public final class ClientTheme {
    public record Theme(int accent,int text,int muted,int panel,int panelOpacity,int hudOpacity,int radius) {}
    private static final Theme[] PRESETS={
        new Theme(0x68B5FF,0xFFFFFF,0xA6B5C8,0x1B202B,88,75,4),
        new Theme(0x8B9CFF,0xF2F4FF,0xA3A9C7,0x161A2E,88,65,4),
        new Theme(0xFFB067,0xFFF6EE,0xC9B8A8,0x2E1F1A,86,65,4),
        new Theme(0x7FE8C3,0xF4FFFA,0xA7C4B9,0x18291F,86,65,4),
        new Theme(0xFF9EC4,0xFFF5F9,0xCDB0BC,0x2E1C25,86,65,4),
        new Theme(0xE6E6E6,0xFFFFFF,0xA0A0A0,0x1A1A1A,90,70,1)
    };
    private static Theme theme=PRESETS[0];
    private static boolean loaded;
    private ClientTheme() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] data=EagRuntime.getStorage("incari.port.theme");
            if (data!=null && data.length<128) parse(new String(data,StandardCharsets.UTF_8),false);
        } catch (RuntimeException ignored) {}
    }
    public static Theme get() { load(); return theme; }
    public static void preset(int index) { load(); theme=PRESETS[Math.floorMod(index,PRESETS.length)]; save(); }
    public static void nextPreset() {
        load();
        int i=0;
        for (int n=0;n<PRESETS.length;n++) if (PRESETS[n].equals(theme)) { i=n+1; break; }
        preset(i);
    }
    public static String code() { load(); return encode(theme); }
    private static String encode(Theme t) {
        return String.format(Locale.ROOT,"incari-theme:%06X-%06X-%06X-%06X-%02X-%02X-%02X",
            t.accent,t.text,t.muted,t.panel,t.panelOpacity,t.hudOpacity,t.radius);
    }
    public static boolean apply(String code) { load(); return parse(code,true); }
    private static boolean parse(String code,boolean persist) {
        try {
            if (code==null || !code.startsWith("incari-theme:") || code.length()>80) return false;
            String[] v=code.substring(13).split("-",-1);
            if (v.length!=7) return false;
            for (int i=0;i<7;i++) if (v[i].length()!=(i<4?6:2) || !v[i].matches("[0-9a-fA-F]+")) return false;
            int[] n=new int[7];
            for (int i=0;i<7;i++) n[i]=Integer.parseInt(v[i],16);
            if (n[4]<40 || n[4]>100 || n[5]>100 || n[6]>8) return false;
            theme=new Theme(n[0],n[1],n[2],n[3],n[4],n[5],n[6]);
            if (persist) save();
            return true;
        } catch (RuntimeException ignored) { return false; }
    }
    public static void change(int field,String hex) {
        load();
        try {
            if (hex==null || !hex.matches("[0-9a-fA-F]{6}")) return;
            int c=Integer.parseInt(hex,16);
            Theme t=theme;
            theme=new Theme(field==0?c:t.accent,field==1?c:t.text,field==2?c:t.muted,
                field==3?c:t.panel,t.panelOpacity,t.hudOpacity,t.radius);
            save();
        } catch (RuntimeException ignored) {}
    }
    public static void cycle(int field) {
        load(); Theme t=theme;
        int p=t.panelOpacity,h=t.hudOpacity,r=t.radius;
        if (field==0) p=p>=100?40:Math.min(100,p+10);
        if (field==1) h=h>=100?0:Math.min(100,h+10);
        if (field==2) r=r>=8?0:r+2;
        theme=new Theme(t.accent,t.text,t.muted,t.panel,p,h,r); save();
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.theme",encode(theme).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static int opaque(int rgb) { return 0xFF000000 | rgb; }
    public static int panel(boolean hud) {
        Theme t=get();
        int opacity=hud?t.hudOpacity:t.panelOpacity;
        return ((opacity*255/100)<<24) | t.panel;
    }
    /** Rounded panel submitted as a single GUI render state. */
    public static void box(GuiGraphicsExtractor g,int x,int y,int w,int h,int color,int radius) {
        if (w<=0 || h<=0) return;
        if (radius<=0) g.fill(x,y,x+w,y+h,color);
        else g.roundedRect(x,y,w,h,radius,color);
    }
    public static void header(GuiGraphicsExtractor g,net.minecraft.client.gui.Font font,String title,int width,int y) {
        Theme t=get();
        int w=Math.min(width-12,Math.max(210,font.width(title)+24));
        box(g,(width-w)/2,y-5,w,20,panel(false),t.radius);
        g.fill((width-w)/2+3,y-2,(width-w)/2+5,y+12,opaque(t.accent));
        g.centeredText(font,title,width/2,y,opaque(t.text));
    }
}
