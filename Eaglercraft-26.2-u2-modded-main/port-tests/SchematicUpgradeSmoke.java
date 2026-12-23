package incari.port;

import incari.features.schematics.format.BlockSpec;
import java.util.Map;

public final class SchematicUpgradeSmoke {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        BlockSpec grass=new BlockSpec("minecraft:grass",Map.of("example","value"));
        check(SchematicPaletteUpgrade.upgrade(grass,3000).name().equals("minecraft:short_grass"));
        check(SchematicPaletteUpgrade.upgrade(grass,3000).properties().equals(grass.properties()));
        check(SchematicPaletteUpgrade.upgrade(grass,3692)==grass);
        check(SchematicPaletteUpgrade.upgrade(grass,100)==grass);
        check(SchematicPaletteUpgrade.upgrade(new BlockSpec("minecraft:grass_path",Map.of()),2000).name().equals("minecraft:dirt_path"));
        check(SchematicPaletteUpgrade.upgrade(new BlockSpec("example:grass",Map.of()),3000).name().equals("example:grass"));
        System.out.println("Schematic palette rename checks passed");
    }
}
