package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.EndecTomfoolery;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.util.zip.GZIPInputStream;

@Mixin(EndecTomfoolery.class)
public abstract class EndecTomfooleryMixin {
    @WrapOperation(method = "lambda$asBytes$8", remap = false, at = @At(value = "INVOKE", remap = false, target = "Ljava/util/zip/GZIPInputStream;readAllBytes()[B"))
    private static byte[] covenshexpatcher$limit(GZIPInputStream in, Operation<byte[]> original) throws IOException {
        return TricksterGuard.readLimited(in);
    }
}
