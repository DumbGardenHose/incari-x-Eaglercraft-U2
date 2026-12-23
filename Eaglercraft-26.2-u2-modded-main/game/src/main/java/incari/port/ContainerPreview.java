package incari.port;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.ItemContainerContents;

/** Client tooltip data for a container's visible item grid. */
public record ContainerPreview(ItemContainerContents contents) implements TooltipComponent {}
