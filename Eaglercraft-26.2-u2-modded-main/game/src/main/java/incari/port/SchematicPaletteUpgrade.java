package incari.port;

import incari.features.schematics.format.BlockSpec;

/** Browser-safe subset of vanilla's block renames. Unknown versions and fixes are left unchanged. */
public final class SchematicPaletteUpgrade {
    private SchematicPaletteUpgrade() {}
    public static BlockSpec upgrade(BlockSpec spec,int version) {
        if (version<1451) return spec; // Pre-flattening numeric states need the full data fixer.
        String name=spec.name();
        if (version<1490 && name.equals("minecraft:melon_block")) name="minecraft:melon";
        if (version<2209 && name.equals("minecraft:bee_hive")) name="minecraft:beehive";
        if (version<2680 && name.equals("minecraft:grass_path")) name="minecraft:dirt_path";
        if (version<3692 && name.equals("minecraft:grass")) name="minecraft:short_grass";
        if (version<4541 && name.equals("minecraft:chain")) name="minecraft:iron_chain";
        return name.equals(spec.name())?spec:new BlockSpec(name,spec.properties());
    }
}
