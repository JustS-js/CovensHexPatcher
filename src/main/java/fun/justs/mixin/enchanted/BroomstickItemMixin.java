package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.common.items.BroomstickItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BroomstickItem.class)
public abstract class BroomstickItemMixin {
    @WrapOperation(method = "useOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean covenshexpatcher$transferName(Level level, Entity broom, Operation<Boolean> original,
                                                 UseOnContext context) {
        Component name = context.getItemInHand().get(DataComponents.CUSTOM_NAME);
        if (name != null) {
            broom.setCustomName(name.copy());
        }
        return original.call(level, broom);
    }
}
