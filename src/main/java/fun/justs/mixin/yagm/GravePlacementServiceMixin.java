package fun.justs.mixin.yagm;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import it.hurts.sskirillss.yagm.component.level.GraveStoneLevels;
import it.hurts.sskirillss.yagm.component.placement.GravePlacementService;
import it.hurts.sskirillss.yagm.data.gravedata.GraveData;
import it.hurts.sskirillss.yagm.nbt.keys.NbtKeys;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(GravePlacementService.class)
public abstract class GravePlacementServiceMixin {
    @WrapOperation(method = "finishPlacement", remap = false,
            at = @At(value = "INVOKE", remap = true,
                    target = "Lit/hurts/sskirillss/yagm/block/entity/GraveStoneBlockEntity;initializeGrave(Ljava/util/UUID;Ljava/lang/String;JLnet/minecraft/network/chat/Component;Ljava/lang/String;Lit/hurts/sskirillss/yagm/component/level/GraveStoneLevels;)V"))
    private static void covenshexpatcher$keepDeathData(GraveStoneBlockEntity grave, UUID owner, String name, long time,
                                                      Component cause, String testament, GraveStoneLevels graveLevel,
                                                      Operation<Void> original, @Local(argsOnly = true) CompoundTag graveData) {
        GraveData loaded = grave.getGraveData();
        long stored = graveData.getLong(NbtKeys.INSTANCE.getDeathTime());
        original.call(grave, owner, name, stored > 0 ? stored : time,
                cause != null ? cause : loaded.getDeathCause(),
                testament != null ? testament : loaded.getTestament(),
                graveLevel);
    }
}
