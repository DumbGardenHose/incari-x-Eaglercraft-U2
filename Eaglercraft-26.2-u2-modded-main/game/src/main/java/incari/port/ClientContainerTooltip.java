package incari.port;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public final class ClientContainerTooltip implements ClientTooltipComponent {
    private final NonNullList<ItemStack> items=NonNullList.withSize(27,ItemStack.EMPTY);
    public ClientContainerTooltip(ContainerPreview preview) { preview.contents().copyInto(items); }
    @Override public int getHeight(Font font) { return 56; }
    @Override public int getWidth(Font font) { return 162; }
    @Override public void extractImage(Font font,int x,int y,int w,int h,GuiGraphicsExtractor g) {
        for (int i=0;i<27;i++) {
            int px=x+(i%9)*18, py=y+(i/9)*18;
            g.fill(px,py,px+17,py+17,0x80333B48);
            ItemStack stack=items.get(i);
            if (!stack.isEmpty()) {
                g.item(stack,px,py);
                g.itemDecorations(font,stack,px,py);
            }
        }
    }
}
