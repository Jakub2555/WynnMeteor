package vip.jakub.meteor_wynn.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.profession.ProfessionUtils;

@Mixin(ClientWorld.class)
public class MixinClientWorld {
    @Inject(method = "disconnect", at = @At("RETURN"))
    public void hkDisconnect(Text resonText, CallbackInfo ci)
    {
        ProfessionUtils.clearCache();
    }
}
