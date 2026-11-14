package fun.justs.mixin.artistry;

import fun.justs.artistry.ArtistryGuard;
import iliiasik.artistry.network.PosterAccess;
import iliiasik.artistry.network.PosterTarget;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PosterAccess.class)
public abstract class PosterAccessMixin {
    @Inject(method = "resolve", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$onlyNearby(ServerPlayer player, PosterTarget target, CallbackInfoReturnable<PosterAccess> cir) {
        if (target instanceof PosterTarget.World world && !ArtistryGuard.canModify(player, world.pos())) {
            cir.setReturnValue(null);
        }
    }
}
