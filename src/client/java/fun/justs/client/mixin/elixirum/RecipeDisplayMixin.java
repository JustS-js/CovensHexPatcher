package fun.justs.client.mixin.elixirum;

import fun.justs.elixirum.ElixirumText;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ars Elixirum: "Recipe" is passed to super() in the constructor, so the title is replaced after construction. */
@Pseudo
@Mixin(targets = "dev.obscuria.elixirum.client.screen.widget.RecipeDisplay")
public abstract class RecipeDisplayMixin {
    @Inject(method = "<init>", at = @At("TAIL"), require = 0)
    private void covenshexpatcher$translateTitle(CallbackInfo ci) {
        AbstractWidget self = (AbstractWidget) (Object) this;
        MutableComponent translated = ElixirumText.translate(self.getMessage().getString());
        if (translated != null) self.setMessage(translated);
    }
}
