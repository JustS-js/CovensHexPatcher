package fun.justs.mixin.partytrick;

import com.ashaxolotl.partytrick.item.component.PartyComponents;
import com.ashaxolotl.partytrick.item.component.TickerOffsetComponent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.enjarai.trickster.item.knot.QuartzKnot;
import dev.enjarai.trickster.spell.EvaluationResult;
import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.ListFragment;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.trick.Trick;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

// Party Trick 4.5.2 still targets Trickster's pre-beta.60 Quartz Knot class.
@Mixin(QuartzKnot.Cracked.class)
public abstract class CrackedQuartzKnotCompatMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item$Properties;component(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Lnet/minecraft/world/item/Item$Properties;"))
    private static <T> Item.Properties covenshexpatcher$initializeOffset(
            Item.Properties properties, DataComponentType<T> type, T value, Operation<Item.Properties> original) {
        return original.call(properties, type, value)
                .component(PartyComponents.TICKER_OFFSET, new TickerOffsetComponent(0));
    }

    @Inject(method = "messageSendBehavior", at = @At("HEAD"), remap = false)
    private void covenshexpatcher$setOffset(Trick<?> source, SpellContext context, ItemStack stack,
                                           Fragment value, CallbackInfo callback) {
        if (value instanceof NumberFragment number) {
            stack.set(PartyComponents.TICKER_OFFSET, new TickerOffsetComponent(number.asInt()));
        }
    }

    @ModifyReturnValue(method = "messageListenBehavior", at = @At("RETURN"), remap = false)
    private EvaluationResult covenshexpatcher$appendOffset(EvaluationResult result,
                                                          @Local(argsOnly = true) ItemStack stack) {
        if (result instanceof ListFragment list) {
            var fragments = new ArrayList<>(list.fragments());
            var offset = stack.get(PartyComponents.TICKER_OFFSET);
            fragments.add(new NumberFragment(offset == null ? 0 : offset.offset()));
            return new ListFragment(fragments);
        }
        return result;
    }
}
