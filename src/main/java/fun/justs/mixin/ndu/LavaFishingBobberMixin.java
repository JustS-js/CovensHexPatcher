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
import guivnf.losttrinkets.api.LostTrinketsAPI;
import guivnf.losttrinkets.item.Itms;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LavaFishingBobberEntity.class)
public abstract class LavaFishingBobberMixin {
    @Shadow(remap = false) @Nullable private Entity hookedEntity;
    @Shadow(remap = false) private int nibble;

    @Shadow(remap = false)
    private LootTable getFishingLootTable(ServerLevel level) { throw new AssertionError(); }

    @Shadow(remap = false)
    private void spawnFishingDrop(Player player, ItemStack stack) { throw new AssertionError(); }

    @Unique private boolean covenshexpatcher$extraCatch;

    @Inject(method = "retrieve", at = @At("HEAD"))
    private void covenshexpatcher$trebleHooks(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingHook self = (FishingHook) (Object) this;
        if (!(self.level() instanceof ServerLevel level) || self.isRemoved() || this.hookedEntity != null || this.nibble <= 0) return;
        Player player = self.getPlayerOwner();
        if (player == null || player.isRemoved() || !player.isAlive() || self.distanceToSqr(player) > 1024.0) return;
        if (!(player.getMainHandItem().getItem() instanceof LavaFishingRodItem)
                && !(player.getOffhandItem().getItem() instanceof LavaFishingRodItem)) return;
        if (!LostTrinketsAPI.getTrinkets(player).isActive(Itms.TREBLE_HOOKS.get())) return;
        LootTable table = this.getFishingLootTable(level);
        this.covenshexpatcher$extraCatch = true;
        try {
            for (int i = 0; i < 2; i++) {
                LootParams params = new LootParams.Builder(level)
                        .withParameter(LootContextParams.ORIGIN, self.position())
                        .withParameter(LootContextParams.TOOL, rod)
                        .withParameter(LootContextParams.THIS_ENTITY, self)
                        .withLuck(player.getLuck())
                        .create(LootContextParamSets.FISHING);
                for (ItemStack stack : table.getRandomItems(params)) this.spawnFishingDrop(player, stack);
            }
        } finally {
            this.covenshexpatcher$extraCatch = false;
        }
    }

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
        if (!this.covenshexpatcher$extraCatch) this.covenshexpatcher$cast(List.of(EntityFragment.from(entity)));
        return original.call(level, entity);
    }
}
