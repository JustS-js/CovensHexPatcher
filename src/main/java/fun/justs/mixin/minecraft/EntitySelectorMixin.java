package fun.justs.mixin.minecraft;

import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Vanilla checks a selector's distance and box last, after its nbt filter. For players an nbt filter saves the whole
 * player, inventory included, so {@code @a[distance=..1.2,nbt={HurtTime:0s}]} saves everyone in the dimension.
 * Checking the position first gives the same result and saves only those in range.
 */
@Mixin(EntitySelector.class)
abstract class EntitySelectorMixin {
    @Shadow @Final private List<Predicate<Entity>> contextFreePredicates;

    @ModifyArg(method = "getPredicate", at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;allOf(Ljava/util/List;)Ljava/util/function/Predicate;"))
    private List<Predicate<Entity>> covenshexpatcher$positionFirst(List<Predicate<Entity>> predicates) {
        // With positional checks this is a fresh list: the context-free predicates followed by the positional ones
        if (predicates != contextFreePredicates) Collections.rotate(predicates, predicates.size() - contextFreePredicates.size());
        return predicates;
    }
}
