package keybindbugfixes.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("quickCraftingButton")
    int getQuickCraftingButton();
    @Accessor("quickCraftSlots")
    Set<Slot> getQuickCraftSlots();
    @Accessor("skipNextRelease")
    boolean getSkipNextRelease();

    @Accessor("skipNextRelease")
    void setSkipNextRelease(boolean skipNextRelease);

    @Invoker("getHoveredSlot")
    SlotWidget invokeGetHoveredSlot();
    @Invoker("isQuickCrafting")
    boolean invokeIsQuickCrafting();
    @Invoker("quickCraftToSlots")
    void invokeQuickCraftToSlots();
    @Invoker("setQuickCrafting")
    void invokeSetQuickCrafting(boolean isQuickCrafting);
    @Invoker("setupQuickCrafting")
    void invokeSetupQuickCrafting(final boolean shouldBeCharitable, final boolean shouldBeGreedy, final boolean cloning, final int button);
    @Invoker("tryPickUpItem")
    void invokeTryPickUpItem(final @Nullable SlotWidget slotWidget, final int slotId, final int button, final boolean cloning, final boolean hasShiftDown);
}