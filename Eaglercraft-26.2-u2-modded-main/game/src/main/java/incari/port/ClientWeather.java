package incari.port;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.world.level.Level;

/** Local weather rendering preferences. No world or server state is changed. */
public final class ClientWeather {
    public enum Mode { WORLD, CLEAR, RAIN, THUNDER, SNOW }
    private static Mode mode=Mode.WORLD;
    private static boolean loaded;
    private ClientWeather() {}
    private static void load() {
        if (loaded) return;
        loaded=true;
        try {
            byte[] bytes=EagRuntime.getStorage("incari.port.weather");
            if (bytes!=null && bytes.length<24) mode=Mode.valueOf(new String(bytes,StandardCharsets.UTF_8));
        } catch (RuntimeException ignored) {}
    }
    public static Mode mode() { load(); return ClientSettings.on(ClientSettings.Toggle.WEATHER)?mode:Mode.WORLD; }
    public static Mode selected() { load(); return mode; }
    public static void next() {
        load(); Mode[] modes=Mode.values(); mode=modes[(mode.ordinal()+1)%modes.length];
        ClientEnvironment.changed();
        try { EagRuntime.setStorage("incari.port.weather",mode.name().getBytes(StandardCharsets.UTF_8)); }
        catch (RuntimeException ignored) {}
    }
    public static float rain(Level level,float partial) {
        return switch (mode()) {
            case WORLD -> level.getRainLevel(partial);
            case CLEAR -> 0F;
            default -> 1F;
        };
    }
    public static float thunder(Level level,float partial) {
        return switch (mode()) {
            case WORLD -> level.getThunderLevel(partial);
            case THUNDER -> 1F;
            default -> 0F;
        };
    }
}
