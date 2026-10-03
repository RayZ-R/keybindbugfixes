package keybindbugfixes.mixin.fix_unknown_scancode;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import keybindbugfixes.config.Config;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Inject(method = "forAllKeyMappings", at = @At("HEAD"), cancellable = true)
    private static void skipUnknownKey(CallbackInfo callbackInfo,
                                 @Local(name = "key", argsOnly = true) InputConstants.Key key) {
        if (Config.FIX_UNKNOWN_SCANCODE.value && key.equals(InputConstants.UNKNOWN)) {
            callbackInfo.cancel();
        }
    }
}