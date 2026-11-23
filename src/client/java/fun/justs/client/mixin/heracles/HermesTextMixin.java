package fun.justs.client.mixin.heracles;

import fun.justs.heracles.HeraclesText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = {
        "earth.terrarium.hermes.HermesWidget",
        "earth.terrarium.hermes.elements.html.details.HtmlDetails",
        "earth.terrarium.hermes.compat.mcef.HtmlIframeElement"
})
public abstract class HermesTextMixin {
    @ModifyConstant(method = {"*", "<init>"}, require = 0, constant = {
            @Constant(stringValue = "An error occurred while rendering this element"),
            @Constant(stringValue = "Details"),
            @Constant(stringValue = "Only https is supported for iframes"),
            @Constant(stringValue = "Host is not allowed")
    })
    private static String covenshexpatcher$translateVisibleText(String text) {
        return HeraclesText.resolveLabel(text);
    }
}
