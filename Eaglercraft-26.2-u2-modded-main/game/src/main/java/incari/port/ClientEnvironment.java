package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Separate visual attribute sampling. The world's clock and gameplay attributes remain untouched. */
public final class ClientEnvironment {
    private static boolean loaded,hold;
    private static int hour=12,revision;
    private static Level level;
    private static EnvironmentAttributeSystem attributes;
    private static final EnvironmentAttributeProbe preview=new EnvironmentAttributeProbe();
    private static long lastTick=Long.MIN_VALUE;
    private static int sampledRevision=-1;
    private ClientEnvironment() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] b=EagRuntime.getStorage("incari.port.skytime");
            if (b==null || b.length>16) return;
            String[] parts=new String(b,StandardCharsets.UTF_8).split(",");
            hold=Boolean.parseBoolean(parts[0]);
            hour=Math.floorMod(Integer.parseInt(parts[1]),24);
        } catch (RuntimeException ignored) {}
    }
    private static void save() {
        changed();
        try { EagRuntime.setStorage("incari.port.skytime",(hold+","+hour).getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static long visualTime(Level world) {
        return ClientSettings.on(ClientSettings.Toggle.WEATHER) && hold()
            ? Math.floorMod(hour()+18,24)*1000L : world.getOverworldClockTime();
    }
    public static void changed() { revision++; }
    public static boolean hold() { load(); return hold; }
    public static int hour() { load(); return hour; }
    public static void toggleHold() { load(); hold=!hold; save(); }
    public static void nextHour() { load(); hour=(hour+1)%24; save(); }
    private static boolean active() {
        return ClientSettings.on(ClientSettings.Toggle.WEATHER) && (hold() || ClientWeather.mode()!=ClientWeather.Mode.WORLD);
    }
    public static EnvironmentAttributeProbe probe(Level current,Vec3 position,EnvironmentAttributeProbe original) {
        if (current==null || !active()) {
            if (level!=null) { level=null; attributes=null; preview.reset(); lastTick=Long.MIN_VALUE; }
            return original;
        }
        if (level!=current || attributes==null) {
            level=current;
            Level bound=current;
            attributes=EnvironmentAttributeSystem.builder().addPreviewLayers(bound,
                clock -> hold() && clock.is(WorldClocks.OVERWORLD)?Math.floorMod(hour()+18,24)*1000L:
                    bound.clockManager().getTotalTicks(clock),
                new WeatherAttributes.WeatherAccess() {
                    @Override public float rainLevel() { return ClientWeather.rain(bound,1); }
                    @Override public float thunderLevel() { return ClientWeather.thunder(bound,1); }
                }).build();
            preview.reset(); lastTick=Long.MIN_VALUE; sampledRevision=-1;
        }
        long tick=current.getGameTime();
        if (sampledRevision!=revision) { preview.reset(); lastTick=Long.MIN_VALUE; sampledRevision=revision; }
        if (tick!=lastTick) {
            attributes.invalidateTickCache();
            preview.tick(current,position,attributes);
            lastTick=tick;
        }
        return preview;
    }
}
