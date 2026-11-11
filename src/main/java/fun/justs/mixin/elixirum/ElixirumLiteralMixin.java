package fun.justs.mixin.elixirum;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.elixirum.ElixirumText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Ars Elixirum: hardcoded English literals in common and client classes -> translation keys (see ElixirumText). */
@Pseudo
@Mixin(targets = {
        "dev.obscuria.elixirum.common.item.ExtractItem",
        "dev.obscuria.elixirum.common.alchemy.elixir.ElixirContents",
        "dev.obscuria.elixirum.server.commands.RegenerateCommand",
        "dev.obscuria.elixirum.client.screen.widget.ProgressDisplay",
        "dev.obscuria.elixirum.client.screen.widget.AbstractDetailsPanel",
        "dev.obscuria.elixirum.client.screen.section.recent.SubSaveButton",
        "dev.obscuria.elixirum.client.screen.section.recent.PanelElixirs",
        "dev.obscuria.elixirum.client.screen.section.compendium.SubNote",
        "dev.obscuria.elixirum.client.screen.section.compendium.PanelCompendium",
        "dev.obscuria.elixirum.client.screen.section.compendium.ContentsType",
        "dev.obscuria.elixirum.client.screen.section.collection.SubRemoveButton",
        "dev.obscuria.elixirum.client.screen.section.collection.PanelCollection"
})
public abstract class ElixirumLiteralMixin {
    @WrapOperation(method = {"*", "<init>", "<clinit>"}, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent covenshexpatcher$translateLiteral(String text, Operation<MutableComponent> original) {
        MutableComponent translated = ElixirumText.translate(text);
        return translated != null ? translated : original.call(text);
    }
}
