package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.blockentity.WritingTableBlockEntity;
import com.ssblur.scriptor.screen.menu.WritingTableMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WritingTableMenu.class)
public abstract class WritingTableMenuMixin {
    @Shadow(remap = false)
    @Final
    private WritingTableBlockEntity table;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkTable(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (table != null) cir.setReturnValue(Container.stillValidBlockEntity(table, player));
    }

    @Inject(method = "quickMoveStack", at = @At("RETURN"))
    private void covenshexpatcher$markChanged(Player player, int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (table != null) table.setChanged();
    }
}
