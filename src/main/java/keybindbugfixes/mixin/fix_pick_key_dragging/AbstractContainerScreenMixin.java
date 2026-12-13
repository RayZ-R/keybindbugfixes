package keybindbugfixes.mixin.fix_pick_key_dragging;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import keybindbugfixes.config.Config;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {
    @Shadow @Final protected T menu;
    @Shadow @Final protected Set<SlotWidget> quickCraftSlots;
    @Shadow private boolean skipNextRelease;
    @Shadow private boolean doubleclick;

    @Unique private boolean isDraggingKey = false;

    @Shadow protected abstract boolean isQuickCrafting();
    @Shadow protected abstract void setQuickCrafting(boolean isQuickCrafting);
    @Shadow protected abstract void recalculateQuickCraftRemaining();
    @Shadow protected abstract @Nullable SlotWidget getHoveredSlot();
    @Shadow protected abstract void setupQuickCrafting(boolean shouldBeCharitable, boolean shouldBeGreedy, boolean cloning, int button);
    @Shadow protected abstract void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput);
    @Shadow protected abstract boolean shouldAddSlotToQuickCraft(SlotWidget slotWidget, ItemStack carried, boolean doublePress);
    @Shadow protected abstract void quickCraftToSlots();

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @ModifyExpressionValue(
            method = "keyPressed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;" +
                            "matches(Lnet/minecraft/client/input/KeyEvent;)Z",
                    ordinal = 1
            )
    )
    private boolean disablePickItemKey(boolean original) {
        return Config.FIX_PICK_KEY_DRAGGING.value ? false : original;
    }

    @Inject(method = "keyPressed", at = @At("TAIL"))
    void startPickKeyDragging(KeyEvent event, CallbackInfoReturnable<Boolean> callbackInfo,
                              @Local(name = "hoveredSlotWidget") SlotWidget hoveredSlotWidget) {
        if (!Config.FIX_PICK_KEY_DRAGGING.value) return;

        if (!event.repeat() && hoveredSlotWidget != null && !this.isQuickCrafting()) {
            boolean cloning = this.minecraft.options.keyPickItem.matches(event)
                    && this.minecraft.player.hasInfiniteMaterials();

            if (cloning) {
                this.skipNextRelease = false;

                if (this.menu.getCarried().isEmpty()) {
                    this.slotClicked(hoveredSlotWidget, hoveredSlotWidget.slot().index, -1, ContainerInput.CLONE);
                } else {
                    this.setupQuickCrafting(false, false, true, -1);
                    this.isDraggingKey = true;
                }
            }
        }
    }

    @Inject(
            method = "keyReleased",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;" +
                            "keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z",
                    ordinal = 0
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/input/KeyEvent;isSelection()Z"
                    )
            )
    )
    void stopPickKeyDragging(KeyEvent event, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (!Config.FIX_PICK_KEY_DRAGGING.value) return;
        if (!this.minecraft.options.keyPickItem.matches(event)) return;

        if (this.skipNextRelease) {
            this.skipNextRelease = false;
            return;
        }

        if (this.isQuickCrafting() && !this.quickCraftSlots.isEmpty()) {
            this.quickCraftToSlots();
        }

        this.setQuickCrafting(false);
        this.isDraggingKey = false;
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (!Config.FIX_PICK_KEY_DRAGGING.value) return;
        if (!this.isDraggingKey) return;

        SlotWidget slotWidget = this.getHoveredSlot();
        ItemStack carried = this.menu.getCarried();
        if (slotWidget != null
                && this.shouldAddSlotToQuickCraft(slotWidget, carried, this.doubleclick)
                && this.quickCraftSlots.add(slotWidget)) {
            this.recalculateQuickCraftRemaining();
        }

        super.mouseMoved(x, y);
    }
}