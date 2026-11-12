package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.ContainerBlockEntityBase;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerBlockEntityBase.class)
public abstract class ContainerBlockEntityBaseMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkBlock(Player player, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Container.stillValidBlockEntity((BlockEntity) (Object) this, player));
    }
}
