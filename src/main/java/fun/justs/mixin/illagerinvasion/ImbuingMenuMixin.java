package fun.justs.mixin.illagerinvasion;

import fuzs.illagerinvasion.world.inventory.ImbuingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ImbuingMenu.class)
public abstract class ImbuingMenuMixin {
    @ModifyConstant(method = "quickMoveStack", constant = @Constant(intValue = 39))
    private int covenshexpatcher$fullInventory(int value) {
        return 40;
    }
}
