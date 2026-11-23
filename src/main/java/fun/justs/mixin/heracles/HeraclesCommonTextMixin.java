package fun.justs.mixin.heracles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.heracles.HeraclesText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
        "earth.terrarium.heracles.api.quests.QuestDisplay",
        "earth.terrarium.heracles.common.commands.BarrierCommand",
        "earth.terrarium.heracles.common.items.BarrierItem"
})
public abstract class HeraclesCommonTextMixin {
    @WrapOperation(method = {"*", "<clinit>"}, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent covenshexpatcher$translateLabel(String text, Operation<MutableComponent> original) {
        MutableComponent label = HeraclesText.label(text);
        return label == null ? original.call(text) : label;
    }

    @WrapOperation(method = "*", require = 0,
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;nullToEmpty(Ljava/lang/String;)Lnet/minecraft/network/chat/Component;", ordinal = 0),
                    @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;nullToEmpty(Ljava/lang/String;)Lnet/minecraft/network/chat/Component;", ordinal = 2)
            })
    private static Component covenshexpatcher$translateBarrierTooltip(String text, Operation<Component> original) {
        MutableComponent label = HeraclesText.label(text);
        return label == null ? original.call(text) : label;
    }
}
