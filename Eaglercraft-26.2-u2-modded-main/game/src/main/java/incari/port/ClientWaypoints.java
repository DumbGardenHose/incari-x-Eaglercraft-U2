package incari.port;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;

/** Local markers for the current world session. Never sent to a server. */
public final class ClientWaypoints {
    public record Marker(String name, int x, int y, int z,int color) {}
    private record Label(Component text,int distance) {}
    private static final int[] COLORS={0x68B5FF,0x62D6A5,0xFFB45D,0xFF77AA,0xB594FF,0xFFFFFF};
    private static int colorIndex;
    private static final Map<Marker,Label> labels=new HashMap<>();
    private static long nextWorldLabels;
    public static int color() { return COLORS[colorIndex]; }
    public static void nextColor() { colorIndex=(colorIndex+1)%COLORS.length; }
    public static int nextMarkerColor(int current) {
        for (int i=0;i<COLORS.length;i++) if (COLORS[i]==current) return COLORS[(i+1)%COLORS.length];
        return COLORS[0];
    }
    private static ClientLevel level;
    private static final List<Marker> markers = new ArrayList<>();
    private static long nextLabel;
    private static String cachedLabel;
    private ClientWaypoints() {}
    private static void sync(Minecraft mc) {
        if (level != mc.level) { level=mc.level; markers.clear(); labels.clear(); nextWorldLabels=0; nextLabel=0; cachedLabel=null; }
    }
    public static List<Marker> list(Minecraft mc) { sync(mc); return List.copyOf(markers); }
    public static void add(Minecraft mc,String name) {
        sync(mc);
        if (mc.player==null || mc.level==null || name==null || name.trim().isEmpty() || markers.size()>=100) return;
        String clean=name.trim();
        if (clean.length()>32) clean=clean.substring(0,32);
        markers.add(new Marker(clean,mc.player.getBlockX(),mc.player.getBlockY(),mc.player.getBlockZ(),color()));
        nextLabel=0;
        ClientHud.notify("Waypoint added");
    }
    public static void remove(Minecraft mc,Marker marker) {
        sync(mc);
        if (markers.remove(marker)) { labels.remove(marker); nextLabel=0; ClientHud.notify("Waypoint removed"); }
    }
    public static boolean update(Minecraft mc,Marker old,String name,int x,int y,int z,int color) {
        sync(mc);
        if (name==null || name.trim().isEmpty() || mc.level==null ||
            x < -30000000 || x > 30000000 || z < -30000000 || z > 30000000 ||
            y < mc.level.getMinY() || y > mc.level.getMaxY()) return false;
        int index=markers.indexOf(old);
        if (index<0) return false;
        String clean=name.trim();
        if (clean.length()>32) clean=clean.substring(0,32);
        markers.set(index,new Marker(clean,x,y,z,color)); labels.remove(old);
        nextLabel=nextWorldLabels=0;
        ClientHud.notify("Waypoint updated"); return true;
    }
    public static void drawMap(net.minecraft.client.gui.GuiGraphicsExtractor g,Minecraft mc,int x,int y,
                               int centerX,int centerZ,int size,int step,int pixels) {
        sync(mc);
        for (Marker m:markers) {
            float px=(m.x-centerX)/(float)step+size/2f, pz=(m.z-centerZ)/(float)step+size/2f;
            if (px<0 || pz<0 || px>=size || pz>=size) continue;
            int sx=x+(int)(px*pixels/size), sy=y+(int)(pz*pixels/size);
            g.fill(sx-2,sy-2,sx+3,sy+3,0xDD111111);
            g.fill(sx-1,sy-1,sx+2,sy+2,0xFF000000|m.color);
        }
    }
    /** Submit local world labels and optional beams in camera-relative coordinates. */
    public static void submit(PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera) {
        Minecraft mc=Minecraft.getInstance();
        sync(mc);
        if (mc.level==null || markers.isEmpty()) return;
        boolean showLabels=ClientSettings.on(ClientSettings.Toggle.WAYPOINT_LABELS);
        boolean showBeams=ClientSettings.on(ClientSettings.Toggle.WAYPOINT_BEAMS);
        if (!showLabels && !showBeams) return;
        long now=System.currentTimeMillis();
        if (now>=nextWorldLabels) { labels.clear(); nextWorldLabels=now+1000; }
        Vec3 eye=camera.pos;
        for (Marker m:markers) {
            double dx=m.x+.5-eye.x,dy=m.y+1.5-eye.y,dz=m.z+.5-eye.z;
            double distance=dx*dx+dy*dy+dz*dz;
            if (distance>192*192) continue;
            if (showLabels && camera.cullFrustum.isVisible(new AABB(m.x-2,m.y,m.z-2,m.x+3,m.y+4,m.z+3))) {
                int meters=(int)Math.sqrt(distance);
                Label label=labels.get(m);
                if (label==null || label.distance()!=meters) {
                    Component text=Component.literal(m.name+" · "+meters+"m").withStyle(style -> style.withColor(m.color));
                    label=new Label(text,meters); labels.put(m,label);
                }
                pose.pushPose();
                pose.translate(dx,dy,dz);
                collector.submitNameTag(pose,Vec3.ZERO,0,label.text(),true,LightCoordsUtil.FULL_BRIGHT,camera);
                pose.popPose();
            }
            if (showBeams) {
                float x=(float)dx,y=(float)(m.y-eye.y),z=(float)dz;
                float top=Math.min(96,mc.level.getMaxY()-m.y);
                if (top<=0) continue;
                int color=0x55000000|m.color;
                collector.submitCustomGeometry(pose,RenderTypes.debugQuads(),(p,buffer) -> {
                    float r=.10F;
                    beamSide(buffer,p,x-r,z-r,x+r,z-r,y,top,color);
                    beamSide(buffer,p,x+r,z-r,x+r,z+r,y,top,color);
                    beamSide(buffer,p,x+r,z+r,x-r,z+r,y,top,color);
                    beamSide(buffer,p,x-r,z+r,x-r,z-r,y,top,color);
                });
            }
        }
    }
    private static void beamSide(com.mojang.blaze3d.vertex.VertexConsumer buffer,PoseStack.Pose pose,
                                 float x0,float z0,float x1,float z1,float y,float height,int color) {
        buffer.addVertex(pose.pose(),x0,y,z0).setColor(color);
        buffer.addVertex(pose.pose(),x1,y,z1).setColor(color);
        buffer.addVertex(pose.pose(),x1,y+height,z1).setColor(color);
        buffer.addVertex(pose.pose(),x0,y+height,z0).setColor(color);
    }
    public static String nearestLabel(Minecraft mc) {
        sync(mc);
        if (mc.player==null || markers.isEmpty()) return null;
        long now=System.currentTimeMillis();
        if (now<nextLabel) return cachedLabel;
        nextLabel=now+250L;
        Marker nearest=null;
        double best=Double.MAX_VALUE;
        for (Marker m: markers) {
            double dx=mc.player.getX()-m.x, dy=mc.player.getY()-m.y, dz=mc.player.getZ()-m.z;
            double d=dx*dx+dy*dy+dz*dz;
            if (d<best) { best=d; nearest=m; }
        }
        cachedLabel=nearest==null?null:nearest.name+" · "+(int)Math.sqrt(best)+"m";
        return cachedLabel;
    }
}
