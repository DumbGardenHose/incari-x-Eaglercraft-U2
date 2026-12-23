package incari.port;

import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.io.StringReader;
import java.io.StringWriter;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Client preferences stored separately from Minecraft's options. */
public final class ClientSettings {
    public enum Toggle {
        FPS("FPS", true), COORDINATES("Coordinates", true), DIRECTION("Direction", false),
        WAYPOINT_LABELS("Waypoint labels", true), WAYPOINT_BEAMS("Waypoint beams", false), GLINT_COLOR("Glint color", false), CPS("Mouse clicks", false), FREELOOK("Freelook", false), WEATHER("Weather preview", false), SATURATION("Food saturation", false), CLOCK("Clock", false), EFFECTS("Status effects", false), KEYS("Keystrokes", false), ARMOR("Armor", false),
        CONTAINER_PREVIEW("Container preview", false), MINIMAP("Minimap", false), BLOCK_OUTLINE("Block outline", false), SKY_TINT("Sky tint", false), HIDE_PARTICLES("Hide particles", false), MOVE_SIDEBAR("Custom scoreboard", false), HIDE_SIDEBAR("Hide scoreboard", false), PANELS("HUD panels", true), RIGHT("HUD on right", false),
        CROSSHAIR("Custom crosshair", false), CLEAR_CHAT("Clear chat", false),
        ZOOM("Zoom", false), FULLBRIGHT("Fullbright", false), NO_FOG("Clear atmospheric fog", false), NO_HURT("Disable hurt tilt", false), LOW_FIRE("Lower fire overlay", false), MOTION_BLUR("Motion blur", false);
        public final String label;
        final boolean initial;
        Toggle(String label, boolean initial) { this.label = label; this.initial = initial; }
    }
    public enum Face {
        VANILLA("Vanilla", ""), INTER("Inter", "inter"), NUNITO("Nunito", "nunito"),
        POPPINS("Poppins", "poppins"), MONO("JetBrains Mono", "jetbrains_mono"),
        RED_HAT("Red Hat Display", "red_hat_display"), MICHROMA("Michroma", "michroma");
        public final String label;
        final String id;
        Face(String label, String id) { this.label = label; this.id = id; }
    }
    public enum Crosshair {
        CROSS, DOT, T, CIRCLE;
        public Crosshair next() { return values()[(ordinal() + 1) % values().length]; }
    }
    private static final Toggle[] TOGGLES = Toggle.values();
    private static final boolean[] flags = new boolean[TOGGLES.length];
    private static Face face = Face.VANILLA;
    private static Crosshair crosshair = Crosshair.CROSS;
    private static int color = 0xFF68B5FF;
    private static int size = 7;
    private static boolean loaded;
    private static final int[] layoutX = {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1};
    private static final int[] layoutY = {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1};
    private static int revision;
    public static int revision() { return revision; }
    private static final int[] COLORS = {0xFF68B5FF, 0xFF62D6A5, 0xFFFFB45D, 0xFFFF77AA, 0xFFFFFFFF};
    private ClientSettings() {}
    private static void load() {
        if (loaded) return;
        loaded = true;
        for (Toggle t : TOGGLES) flags[t.ordinal()] = t.initial;
        try {
            byte[] data = EagRuntime.getStorage("incari.port.preferences");
            if (data == null || data.length > 16384) return;
            Properties p = new Properties();
            p.load(new StringReader(new String(data, StandardCharsets.UTF_8)));
            for (Toggle t : TOGGLES) flags[t.ordinal()] = Boolean.parseBoolean(p.getProperty(t.name(), Boolean.toString(t.initial)));
            for (int i=0;i<layoutX.length;i++) {
                layoutX[i]=Math.max(-1,Math.min(1000,Integer.parseInt(p.getProperty("x"+i,"-1"))));
                layoutY[i]=Math.max(-1,Math.min(1000,Integer.parseInt(p.getProperty("y"+i,"-1"))));
            }
            face = Face.valueOf(p.getProperty("face", "VANILLA"));
            crosshair = Crosshair.valueOf(p.getProperty("crosshair", "CROSS"));
            color = COLORS[Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length)];
            size = Math.max(3, Math.min(15, Integer.parseInt(p.getProperty("size", "7"))));
        } catch (RuntimeException | java.io.IOException ignored) { }
    }
    private static byte[] snapshot() throws java.io.IOException {
        StringBuilder out = new StringBuilder();

        for (Toggle t : TOGGLES) {
            out.append(t.name()).append('=')
               .append(flags[t.ordinal()]).append((char) 10);
        }

        for (int i = 0; i < layoutX.length; i++) {
            out.append("x").append(i).append('=').append(layoutX[i]).append((char) 10);
            out.append("y").append(i).append('=').append(layoutY[i]).append((char) 10);
        }

        out.append("face=").append(face.name()).append((char) 10);
        out.append("crosshair=").append(crosshair.name()).append((char) 10);

        int index = 0;
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) index = i;
        }

        out.append("color=").append(index).append((char) 10);
        out.append("size=").append(size).append((char) 10);
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }
    private static void save() {
        try { EagRuntime.setStorage("incari.port.preferences",snapshot()); }
        catch (RuntimeException | java.io.IOException ignored) { }
    }
    public static void saveProfile(int slot) {
        load();
        if (slot<0 || slot>2) return;
        try { EagRuntime.setStorage("incari.port.profile."+slot,snapshot()); }
        catch (RuntimeException | java.io.IOException ignored) { }
    }
    public static boolean hasProfile(int slot) {
        if (slot<0 || slot>2) return false;
        try { return EagRuntime.getStorage("incari.port.profile."+slot)!=null; }
        catch (RuntimeException ignored) { return false; }
    }
    public static boolean loadProfile(int slot) {
        load();
        if (slot<0 || slot>2) return false;
        try {
            byte[] data=EagRuntime.getStorage("incari.port.profile."+slot);
            if (data==null || data.length>16384) return false;
            Properties p=new Properties();
            p.load(new StringReader(new String(data,StandardCharsets.UTF_8)));
            // Validate all values before changing the active profile.
            Face newFace=Face.valueOf(p.getProperty("face","VANILLA"));
            Crosshair newCrosshair=Crosshair.valueOf(p.getProperty("crosshair","CROSS"));
            int newColor=COLORS[Math.floorMod(Integer.parseInt(p.getProperty("color","0")),COLORS.length)];
            int newSize=Math.max(3,Math.min(15,Integer.parseInt(p.getProperty("size","7"))));
            int[] nx=new int[layoutX.length], ny=new int[layoutY.length];
            for (int i=0;i<nx.length;i++) {
                nx[i]=Math.max(-1,Math.min(1000,Integer.parseInt(p.getProperty("x"+i,"-1"))));
                ny[i]=Math.max(-1,Math.min(1000,Integer.parseInt(p.getProperty("y"+i,"-1"))));
            }
            for (Toggle t:TOGGLES) flags[t.ordinal()]=Boolean.parseBoolean(p.getProperty(t.name(),Boolean.toString(t.initial)));
            System.arraycopy(nx,0,layoutX,0,nx.length);
            System.arraycopy(ny,0,layoutY,0,ny.length);
            face=newFace; crosshair=newCrosshair; color=newColor; size=newSize; revision++;
            save(); return true;
        } catch (RuntimeException | java.io.IOException ignored) { return false; }
    }
    public static boolean on(Toggle t) { load(); return flags[t.ordinal()]; }
    public static void toggle(Toggle t) { load(); flags[t.ordinal()] = !flags[t.ordinal()]; save(); }
    public static Face face() { load(); return face; }
    public static void nextFace() { load(); face = Face.values()[(face.ordinal()+1)%Face.values().length]; revision++; save(); }
    public static Crosshair crosshair() { load(); return crosshair; }
    public static void nextCrosshair() { load(); crosshair = crosshair.next(); save(); }
    public static int color() { load(); return color; }
    public static void nextColor() {
        load();
        for (int i=0; i<COLORS.length; i++) if (COLORS[i]==color) { color=COLORS[(i+1)%COLORS.length]; break; }
        save();
    }
    public static int size() { load(); return size; }
    public static void nextSize() { load(); size = size >= 15 ? 3 : size+2; save(); }
    public static int layoutX(int slot) { load(); return layoutX[slot]; }
    public static int layoutY(int slot) { load(); return layoutY[slot]; }
    public static void move(int slot,int x,int y,int width,int height,boolean persist) {
        load();
        layoutX[slot]=Math.max(0,Math.min(1000,Math.round(1000f*x/Math.max(1,width))));
        layoutY[slot]=Math.max(0,Math.min(1000,Math.round(1000f*y/Math.max(1,height))));
        if (persist) save();
    }
    public static void saveLayout() { load(); save(); }
    public static void resetLayout() {
        load(); java.util.Arrays.fill(layoutX,-1); java.util.Arrays.fill(layoutY,-1); save();
    }
    public static Component text(String value) {
        Face f = face();
        Component c = Component.literal(value);
        return f == Face.VANILLA ? c : c.copy().withStyle(s -> s.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("incari", f.id))));
    }
}
