package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.blockentity.PhasedBlockBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

@Mixin(value = PhasedBlockBlockEntity.class, remap = false)
public class PhasedBlockBlockEntityMixin {
    @Inject(method = "setPhasedBlockState", at = @At("HEAD"))
    private void covenshexpatcher$closeStaleMenus(BlockState state, CallbackInfo ci) {
        if (!(((PhasedBlockBlockEntity) (Object) this).getLevel() instanceof ServerLevel level)) return;
        for (ServerPlayer player : new ArrayList<>(level.players()))
            if (player.containerMenu != player.inventoryMenu && !player.containerMenu.stillValid(player))
                player.closeContainer();
    }
}
