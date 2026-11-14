package fun.justs.mixin.artistry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.artistry.ArtistryGuard;
import iliiasik.artistry.network.UploadImageC2SPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(UploadImageC2SPacket.class)
public abstract class UploadImageC2SPacketMixin {
    @WrapOperation(method = "read", remap = false,
            at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/network/RegistryFriendlyByteBuf;readInt()I"))
    private static int covenshexpatcher$checkLength(RegistryFriendlyByteBuf buf, Operation<Integer> original) {
        return ArtistryGuard.checkImageLength(original.call(buf), buf.readableBytes());
    }
}
