package incari.port;

/** Runtime switches for comparing the optimized paths with their reference paths. */
public final class ClientPerformance {
    private static volatile boolean radix=true, terrainCache=true, particleInstances=false;
    private ClientPerformance() {}
    public static boolean particleInstances() { return particleInstances; }
    public static void toggleParticleInstances() { particleInstances=!particleInstances; }
    public static boolean radix() { return radix; }
    public static boolean terrainCache() { return terrainCache; }
    public static void toggleRadix() { radix=!radix; }
    public static void toggleTerrainCache() { terrainCache=!terrainCache; }
}
