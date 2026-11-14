package fun.justs.mixin.yagm;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.hurts.sskirillss.yagm.command.YAGMCommands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(YAGMCommands.class)
public abstract class YAGMCommandsMixin {
    @WrapOperation(method = "restoreGrave", remap = false,
            at = @At(value = "INVOKE", remap = true,
                    target = "Lit/hurts/sskirillss/yagm/util/ContainerUtils;restoreFullGrave(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/nbt/CompoundTag;)V"))
    private static void covenshexpatcher$consumeSourceGrave(ServerPlayer player, CompoundTag graveData, Operation<Void> original) {
        original.call(player, graveData);
        RestoreKeyInvoker.covenshexpatcher$cleanupSourceGrave(player, graveData);
    }
}
