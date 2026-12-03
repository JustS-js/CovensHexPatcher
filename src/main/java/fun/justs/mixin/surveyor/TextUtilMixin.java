package fun.justs.mixin.surveyor;

import folk.sisby.surveyor.util.TextUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = TextUtil.class, remap = false)
public abstract class TextUtilMixin {
    @ModifyVariable(method = "stripInteraction", at = @At("HEAD"), argsOnly = true)
    private static Component covenshexpatcher$stripTranslationArguments(Component text) {
        if (!(text.getContents() instanceof TranslatableContents translation)) {
            return text;
        }

        // Item hover data in death messages needs registries that Surveyor's NbtOps lacks.
        Object[] arguments = translation.getArgs().clone();
        for (int i = 0; i < arguments.length; i++) {
            if (arguments[i] instanceof Component argument) {
                arguments[i] = TextUtil.stripInteraction(argument);
            }
        }

        MutableComponent sanitized = Component.translatableWithFallback(
                translation.getKey(), translation.getFallback(), arguments).setStyle(text.getStyle());
        sanitized.getSiblings().addAll(text.getSiblings());
        return sanitized;
    }
}
