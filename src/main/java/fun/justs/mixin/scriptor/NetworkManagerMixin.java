package fun.justs.mixin.scriptor;

import com.ssblur.unfocused.network.NetworkManager;
import fun.justs.scriptor.ScriptorGuard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(value = NetworkManager.class, remap = false)
public class NetworkManagerMixin {
    @ModifyVariable(method = "registerC2S", at = @At("HEAD"), argsOnly = true)
    private <T> NetworkManager.C2SReceiver<T> covenshexpatcher$guard(NetworkManager.C2SReceiver<T> receiver, ResourceLocation location) {
        return ScriptorGuard.wrap(location, receiver);
    }
}
