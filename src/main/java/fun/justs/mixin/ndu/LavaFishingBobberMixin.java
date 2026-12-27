package fun.justs.mixin.ndu;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.scouter.netherdepthsupgrade.entity.entities.LavaFishingBobberEntity;
import com.scouter.netherdepthsupgrade.items.LavaFishingRodItem;
import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.ItemTriggerHelper;
import dev.enjarai.trickster.spell.fragment.EntityFragment;
import dev.enjarai.trickster.spell.fragment.VectorFragment;
import fun.justs.ndu.LavaFishingExtraCatch;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LavaFishingBobberEntity.class)
public abstract class LavaFishingBobberMixin {
    @Unique
    private void covenshexpatcher$cast(List<Fragment> arguments) {
        if (((FishingHook) (Object) this).getPlayerOwner() instanceof ServerPlayer player) {
            ItemStack main = player.getMainHandItem();
            ItemStack stack = main.getItem() instanceof LavaFishingRodItem ? main : player.getOffhandItem();
            ItemTriggerHelper.trigger(player, stack, arguments);
        }
    }

    @Inject(method = "pullEntity", at = @At("HEAD"))
    private void covenshexpatcher$triggerHookedEntity(Entity entity, CallbackInfo ci) {
        this.covenshexpatcher$cast(List.of(EntityFragment.from(entity)));
    }

    @Inject(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lcom/scouter/netherdepthsupgrade/entity/entities/LavaFishingBobberEntity;onGround()Z"))
    private void covenshexpatcher$triggerPosition(ItemStack rod, CallbackInfoReturnable<Integer> cir, @Local(ordinal = 0) int rodDamage) {
        if (rodDamage == 0) this.covenshexpatcher$cast(List.of(VectorFragment.of(((Entity) (Object) this).position())));
    }

    @WrapOperation(method = {"spawnFishingDrop", "spawnItemDrop"}, remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean covenshexpatcher$triggerCaughtEntity(Level level, Entity entity, Operation<Boolean> original) {
        if (!((Object) this instanceof LavaFishingExtraCatch extraCatch) || !extraCatch.covenshexpatcher$isExtraCatch()) {
            this.covenshexpatcher$cast(List.of(EntityFragment.from(entity)));
        }
        return original.call(level, entity);
    }
}
