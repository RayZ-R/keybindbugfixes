package keybindbugfixes.mixin.fix_modifier_sticky_key;

import com.llamalad7.mixinextras.sugar.Local;
import keybindbugfixes.ToggleKeyStates;
import keybindbugfixes.config.Config;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "dropItem", at = @At("HEAD"))
    private void revertDropStackModifierKey(CallbackInfo callbackInfo,
                                            @Local(name = "all", argsOnly = true) boolean all) {
        if (Config.FIX_MODIFIER_STICKY_KEY.value && all) {
            ToggleKeyStates.revertControl();
        }
    }
}