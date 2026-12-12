package vip.jakub.meteor_wynn.mixin;

import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vip.jakub.meteor_wynn.modules.AutoProfession;

@Mixin(Mouse.class)
public class MixinMouse {
    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void hkUpdateMouse(double timeDelta, CallbackInfo ci) {
        if (Modules.get().isActive(AutoProfession.class))
            ci.cancel();
    }
}
