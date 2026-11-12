package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfIdentifier;
import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfInventory;
import net.favouriteless.enchanted.common.enchanted.poppet.shelf.PoppetShelfManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PoppetShelfManager.class, remap = false)
public abstract class PoppetShelfManagerMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void covenshexpatcher$clearReferences(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        PoppetShelfManager self = (PoppetShelfManager) (Object) this;
        PoppetShelfInventory inventory = self.get(new PoppetShelfIdentifier(level.dimension(), pos));
        if (inventory != null) {
            for (int i = 0; i < inventory.getContainerSize(); i++) self.dereference(inventory.getItem(i));
        }
        self.setDirty();
    }
}
