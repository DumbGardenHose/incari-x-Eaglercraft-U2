package incari.port;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

/** Keeps the toggle in sync with the built-in resource pack selection. */
public final class ClientOldTextures {
    private static final String ID="programmer_art";
    private ClientOldTextures() {}
    public static boolean available(Minecraft mc) {
        Pack pack=mc.getResourcePackRepository().getPack(ID);
        return pack!=null && pack.getCompatibility().isCompatible();
    }
    public static String label(Minecraft mc) {
        if (!available(mc)) return "Old textures unavailable";
        return "Old textures: "+(mc.getResourcePackRepository().getSelectedIds().contains(ID)?"On":"Off");
    }
    public static void toggle(Minecraft mc) {
        if (!available(mc)) return;
        PackRepository repo=mc.getResourcePackRepository();
        List<String> selected=new ArrayList<>();
        for (Pack pack:repo.getSelectedPacks()) selected.add(pack.getId());
        if (!selected.remove(ID)) selected.add(ID);
        repo.setSelected(selected);
        mc.options.updateResourcePacks(repo);
    }
}
