package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetReference;
import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfIdentifier;
import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfInventory;
import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(value = PoppetReference.class, remap = false)
public abstract class PoppetReferenceMixin {
    @Shadow @Final private PoppetShelfIdentifier shelf;
    @Shadow @Final private int slot;
    @Shadow @Final private ItemStack stack;

    @Inject(method = "tryConsume", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$onlyLiveStack(ServerPlayer player, Predicate<ItemStack> predicate, CallbackInfoReturnable<Boolean> cir) {
        ServerLevel level = player.server.getLevel(shelf.dimension());
        if (level == null) {
            cir.setReturnValue(false);
            return;
        }
        PoppetShelfInventory inventory = PoppetShelfManager.get(level).get(shelf);
        if (inventory == null || inventory.getItem(slot) != stack) cir.setReturnValue(false);
    }
}
