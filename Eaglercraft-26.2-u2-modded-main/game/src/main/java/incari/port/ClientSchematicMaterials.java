package incari.port;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import incari.features.schematics.format.BlockSpec;
import incari.features.schematics.format.Schematic;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/** Item estimates for the imported palette. These are placement costs, not recipes. */
public final class ClientSchematicMaterials {
    public record Row(Item item,String id,int total) {}
    private static List<Row> rows=List.of();
    private static Item[] itemOf=new Item[0];
    private static int[] costOf=new int[0];
    private static Map<Item,Integer> remaining=Map.of(), working;
    private ClientSchematicMaterials() {}
    public static List<Row> rows() { return rows; }
    static int cost(BlockSpec spec) {
        if (spec.isNothing() || spec.isAir() || spec.property("half","").equals("upper")
            || spec.property("part","").equals("head")) return 0;
        if (spec.name().endsWith("_slab") && spec.property("type","").equals("double")) return 2;
        for (String key:new String[]{"candles","pickles","eggs","layers","flower_amount","segment_amount"}) {
            String n=spec.properties().get(key);
            if (n!=null) try { return Math.max(1,Math.min(64,Integer.parseInt(n))); }
            catch (NumberFormatException ignored) { return 1; }
        }
        return 1;
    }
    static void rebuild(Schematic schematic,BlockState[] states) {
        Map<Item,Integer> totals=new LinkedHashMap<>();
        itemOf=new Item[states.length]; costOf=new int[states.length];
        for (int i=1;i<states.length;i++) {
            if (states[i]==null) continue;
            Item item=states[i].getBlock().asItem();
            int count=schematic.count(i)*cost(schematic.palette().get(i));
            if (item!=Items.AIR && count>0) {
                itemOf[i]=item; costOf[i]=cost(schematic.palette().get(i));
                totals.merge(item,count,Integer::sum);
            }
        }
        List<Row> result=new ArrayList<>();
        totals.forEach((item,count) -> result.add(new Row(item,BuiltInRegistries.ITEM.getKey(item).toString(),count)));
        result.sort(Comparator.comparingInt(Row::total).reversed().thenComparing(Row::id));
        rows=List.copyOf(result);
        remaining=Map.copyOf(totals); working=null;
    }
    static void clear() { rows=List.of(); itemOf=new Item[0]; costOf=new int[0]; remaining=Map.of(); working=null; }
    static void beginScan() {
        working=new LinkedHashMap<>();
        for (Row row:rows) working.put(row.item(),row.total());
    }
    static void matched(int paletteIndex) {
        if (working==null || paletteIndex<0 || paletteIndex>=itemOf.length) return;
        Item item=itemOf[paletteIndex];
        if (item!=null) working.computeIfPresent(item,(k,n) -> Math.max(0,n-costOf[paletteIndex]));
    }
    static void finishScan() { if (working!=null) { remaining=Map.copyOf(working); working=null; } }
    public static int remaining(Item item) { return remaining.getOrDefault(item,0); }
    public static int carried(Inventory inventory,Item item) {
        int count=0;
        for (int i=0;i<inventory.getContainerSize();i++)
            if (inventory.getItem(i).getItem()==item) count+=inventory.getItem(i).getCount();
        return count;
    }
}
