package keybindbugfixes.mixin.fix_pick_key_dragging;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import keybindbugfixes.KeybindBugFixes;
import keybindbugfixes.config.Config;
import keybindbugfixes.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @WrapOperation(
            method = "keyPress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;" +
                            "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
            )
    )
    private static boolean startPickKeyDragging(Screen screen, KeyEvent event, Operation<Boolean> original,
                                                @Local(name = "action", argsOnly = true) int action) {
        boolean processed = original.call(screen, event);

        if (screen instanceof AbstractContainerScreen<?> containerScreen
                && Config.FIX_PICK_KEY_DRAGGING.value
                && action == InputConstants.PRESS
                && !processed) {
            AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) containerScreen;
            SlotWidget hoveredSlotWidget = accessor.invokeGetHoveredSlot();

            if (KeybindBugFixes.minecraft.options.keyPickItem.matches(event)
                    && KeybindBugFixes.minecraft.player.hasInfiniteMaterials()
                    && hoveredSlotWidget != null
                    && !accessor.invokeIsQuickCrafting()) {

                accessor.setSkipNextRelease(false);

                if (containerScreen.getMenu().getCarried().isEmpty()) {
                    accessor.invokeTryPickUpItem(hoveredSlotWidget, hoveredSlotWidget.slot().index, -1, true, false);
                } else {
                    accessor.invokeSetupQuickCrafting(false, false, true, -1);
                    KeybindBugFixes.draggingPickKey = true;
                }
            }
        }

        return processed;
    }

    @WrapOperation(
            method = "keyPress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;" +
                            "keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z"
            )
    )
    private static boolean stopPickKeyDragging(Screen screen, KeyEvent event, Operation<Boolean> original) {
        boolean processed = original.call(screen, event);

        if (screen instanceof AbstractContainerScreen<?> containerScreen
                && Config.FIX_PICK_KEY_DRAGGING.value) {
            AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) containerScreen;

            if (accessor.invokeIsQuickCrafting() && accessor.getQuickCraftingButton() != -1) {
                accessor.invokeSetQuickCrafting(false);
                accessor.getQuickCraftSlots().clear();
                accessor.setSkipNextRelease(true);
                return processed;
            }

            if (accessor.getSkipNextRelease()) {
                accessor.setSkipNextRelease(false);
                return processed;
            }

            if (accessor.invokeIsQuickCrafting() && !accessor.getQuickCraftSlots().isEmpty()) {
                accessor.invokeQuickCraftToSlots();
            }

            accessor.invokeSetQuickCrafting(false);
            KeybindBugFixes.draggingPickKey = false;
        }

        return processed;
    }
}