package incari.port;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import static incari.port.ClientSettings.Toggle.*;

/** Client-only HUD elements, drawn using the 26.2 GUI extraction API. */
public final class ClientHud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static String notice = "";
    private static long noticeUntil;
    private static int lastFps = -1, bx = Integer.MIN_VALUE, by, bz, lastRevision = -1;
    private static final int[][] bounds = new int[10][4];
    private static final int[][] screenBounds=new int[10][4];
    public static int[] bounds(int slot) {
        int[] src=bounds[slot],dst=screenBounds[slot];
        float scale=ClientHudLayout.scale();
        for (int i=0;i<4;i++) dst[i]=Math.round(src[i]*scale);
        return dst;
    }
    private static int logicalWidth(GuiGraphicsExtractor g) { return (int)(g.guiWidth()/ClientHudLayout.scale()); }
    private static int logicalHeight(GuiGraphicsExtractor g) { return (int)(g.guiHeight()/ClientHudLayout.scale()); }
    private static int place(GuiGraphicsExtractor g,int slot,int w,int h,int defaultY) {
        int defaultX=ClientSettings.on(RIGHT) ? logicalWidth(g)-w-6 : 6;
        int nx=ClientSettings.layoutX(slot), ny=ClientSettings.layoutY(slot);
        int x=nx<0?defaultX:Math.round(nx*logicalWidth(g)/1000f);
        int y=ny<0?defaultY:Math.round(ny*logicalHeight(g)/1000f);
        x=Math.max(0,Math.min(Math.max(0,logicalWidth(g)-w),x));
        y=Math.max(0,Math.min(Math.max(0,logicalHeight(g)-h),y));
        bounds[slot][0]=x; bounds[slot][1]=y; bounds[slot][2]=w; bounds[slot][3]=h;
        return x;
    }
    private static long nextClock, nextEffect;
    private static Component clockText=Component.empty();
    private static java.util.List<Component> effectTexts=java.util.List.of();
    private static Component fpsText = Component.empty(), xyzText = Component.empty();
    private static Component clickText=Component.empty();
    private static int lastLeft=-1,lastRight=-1;
    private static Component directionText=Component.empty(),waypointText=Component.empty();
    private static String lastDirection="",lastWaypoint="";
    private static final java.util.IdentityHashMap<Component,Integer> widths=new java.util.IdentityHashMap<>();
    private static net.minecraft.client.gui.Font widthFont;
    private static int widthFrames;
    private static int width(Minecraft mc,Component text) {
        if (widthFont!=mc.font || widths.size()>=128) { widths.clear(); widthFont=mc.font; }
        Integer kept=widths.get(text);
        if (kept!=null) return kept;
        int value=mc.font.width(text); widths.put(text,value); return value;
    }
    private ClientHud() {}

    public static void notify(String message) {
        notice = message;
        noticeUntil = System.currentTimeMillis() + 2500L;
    }
    public static void message(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) mc.gui.hud.getChat().addClientSystemMessage(
            Component.literal("[Client] ").withStyle(s -> s.withColor(ClientSettings.color()))
                .append(ClientSettings.text(message)));
    }
    public static void extract(GuiGraphicsExtractor g) {
        float scale=ClientHudLayout.scale();
        g.pose().pushMatrix();
        try {
            g.pose().scale(scale,scale);
            extractScaled(g);
        } finally { g.pose().popMatrix(); }
    }
    private static void extractScaled(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (++widthFrames>=64) { widths.clear(); widthFrames=0; }
        for (int[] b:bounds) b[2]=b[3]=0;
        if (lastRevision!=ClientSettings.revision()) {
            lastRevision=ClientSettings.revision(); lastFps=-1; bx=Integer.MIN_VALUE; nextClock=nextEffect=0;
            lastDirection=lastWaypoint=""; lastLeft=lastRight=-1; widths.clear();
        }
        int y=6;
        if (ClientSettings.on(FPS)) {
            int fps=mc.getFps();
            if (fps != lastFps) { lastFps=fps; fpsText=ClientSettings.text(fps+" FPS"); }
            y=panel(g,mc,fpsText,y,0);
        }
        if (ClientSettings.on(COORDINATES)) {
            int x=mc.player.getBlockX(), py=mc.player.getBlockY(), z=mc.player.getBlockZ();
            if (x!=bx || py!=by || z!=bz) {
                bx=x; by=py; bz=z;
                xyzText=ClientSettings.text("XYZ "+x+" / "+py+" / "+z);
            }
            y=panel(g,mc,xyzText,y,1);
        }
        if (ClientSettings.on(DIRECTION)) {
            String direction=mc.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
            if (!direction.equals(lastDirection)) { lastDirection=direction; directionText=ClientSettings.text(direction); }
            y=panel(g,mc,directionText,y,2);
        }
        if (ClientSettings.on(CLOCK)) {
            long now=System.currentTimeMillis();
            if (now>=nextClock) { clockText=ClientSettings.text(LocalTime.now().format(TIME)); nextClock=now+1000; }
            y=panel(g,mc,clockText,y,3);
        }
        if (ClientSettings.on(CPS)) {
            long now=net.minecraft.util.Util.getMillis();
            int left=ClientClicks.count(0,now), right=ClientClicks.count(1,now);
            if (left!=lastLeft || right!=lastRight) {
                lastLeft=left; lastRight=right; clickText=ClientSettings.text(left+" | "+right+" CPS");
            }
            y=panel(g,mc,clickText,y,9);
        }
        if (ClientSettings.on(KEYS)) {
            int x=place(g,4,61,42,y);
            int ky=bounds[4][1];
            key(g,mc,mc.options.keyUp,x+21,ky,"↑");
            key(g,mc,mc.options.keyLeft,x,ky+21,"←");
            key(g,mc,mc.options.keyDown,x+21,ky+21,"↓");
            key(g,mc,mc.options.keyRight,x+42,ky+21,"→");
            y+=46;
        }
        if (ClientSettings.on(ARMOR)) {
            int x=place(g,5,96,27,y);
            int ay=bounds[5][1];
            for (int i=0;i<=ARMOR_SLOTS.length;i++) {
                ItemStack stack=i==ARMOR_SLOTS.length?mc.player.getMainHandItem():mc.player.getItemBySlot(ARMOR_SLOTS[i]);
                g.item(stack,x,ay);
                g.itemDecorations(mc.font,stack,x,ay);
                if (stack.isDamageableItem()) {
                    int remaining=Math.max(0,stack.getMaxDamage()-stack.getDamageValue());
                    int percent=100*remaining/Math.max(1,stack.getMaxDamage());
                    int color=percent<20?0xFFFF5555:percent<50?0xFFFFB45D:0xFF62D6A5;
                    String label=percent+"%";
                    g.text(mc.font,label,x+8-mc.font.width(label)/2,ay+18,color,true);
                }
                x+=19;
            }
            y+=30;
        }
        if (ClientSettings.on(EFFECTS)) {
            long now=System.currentTimeMillis();
            if (now>=nextEffect) {
                nextEffect=now+500L;
                java.util.List<Component> entries=new java.util.ArrayList<>();
                for (net.minecraft.world.effect.MobEffectInstance effect:mc.player.getActiveEffects()) {
                    String name=Component.translatable(effect.getDescriptionId()).getString();
                    String duration=net.minecraft.world.effect.MobEffectUtil.formatDuration(effect,1.0F,20.0F).getString();
                    entries.add(ClientSettings.text(name+" "+(effect.getAmplifier()+1)+" · "+duration));
                }
                effectTexts=java.util.List.copyOf(entries);
            }
            if (!effectTexts.isEmpty()) {
                int w=0;
                for (Component entry:effectTexts) w=Math.max(w,width(mc,entry)+10);
                int h=effectTexts.size()*18-3;
                int x=place(g,7,w,h,y), ey=bounds[7][1];
                for (Component entry:effectTexts) {
                    if (ClientSettings.on(PANELS)) {
                        ClientTheme.box(g,x,ey,w,15,ClientTheme.panel(true),Math.min(2,ClientTheme.get().radius()));
                        g.fill(x+1,ey+3,x+3,ey+12,ClientTheme.opaque(ClientTheme.get().accent()));
                    }
                    g.text(mc.font,entry,x+5,ey+3,ClientTheme.opaque(ClientTheme.get().text()),!ClientSettings.on(PANELS));
                    ey+=18;
                }
                y+=h+3;
            }
        }
        String waypoint=ClientWaypoints.nearestLabel(mc);
        if (waypoint != null) {
            if (!waypoint.equals(lastWaypoint)) { lastWaypoint=waypoint; waypointText=ClientSettings.text(waypoint); }
            y=panel(g,mc,waypointText,y,6);
        }
        if (ClientSettings.on(MINIMAP)) {
            int size=ClientMinimap.pixels();
            int x=place(g,8,size,size,y);
            ClientMinimap.draw(g,mc,x,bounds[8][1]);
        }
        if (System.currentTimeMillis()<noticeUntil) {
            Component text=ClientSettings.text(notice);
            int w=mc.font.width(text), x=(logicalWidth(g)-w)/2, bottom=logicalHeight(g)-48;
            g.fill(x-5,bottom-3,x+w+5,bottom+12,0xC01B202B);
            g.text(mc.font,text,x,bottom,0xFFFFFFFF,false);
        }
    }
    private static int panel(GuiGraphicsExtractor g,Minecraft mc,Component text,int y,int slot) {
        int w=width(mc,text)+10, x=place(g,slot,w,15,y);
        int py=bounds[slot][1];
        if (ClientSettings.on(PANELS)) {
            ClientTheme.box(g,x,py,w,15,ClientTheme.panel(true),Math.min(2,ClientTheme.get().radius()));
            g.fill(x+1,py+3,x+3,py+12,ClientTheme.opaque(ClientTheme.get().accent()));
        }
        g.text(mc.font,text,x+5,py+3,ClientTheme.opaque(ClientTheme.get().text()),!ClientSettings.on(PANELS));
        return y+18;
    }
    private static void key(GuiGraphicsExtractor g,Minecraft mc,KeyMapping key,int x,int y,String label) {
        g.fill(x,y,x+19,y+19,key.isDown()?ClientSettings.color():0xC01B202B);
        g.centeredText(mc.font,label,x+9,y+5,0xFFFFFFFF);
    }
}
