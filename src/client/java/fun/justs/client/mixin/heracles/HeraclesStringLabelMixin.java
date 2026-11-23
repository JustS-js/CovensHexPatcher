package fun.justs.client.mixin.heracles;

import fun.justs.heracles.HeraclesText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = {
        "earth.terrarium.heracles.client.ui.modals.GroupSettingsModal",
        "earth.terrarium.heracles.client.components.quest.editor.overlays.LinkModal",
        "earth.terrarium.heracles.client.ui.quest.DescriptionQuestScreen",
        "earth.terrarium.heracles.client.widgets.modals.TextInputModal",
        "earth.terrarium.heracles.client.ui.quests.GroupEntry",
        "earth.terrarium.heracles.client.screens.QuestTutorialScreen"
})
public abstract class HeraclesStringLabelMixin {
    @ModifyArg(method = {"*", "<init>"}, require = 0,
            at = @At(value = "INVOKE", remap = false,
                    target = "Learth/terrarium/olympus/client/components/textbox/TextBox;withPlaceholder(Ljava/lang/String;)Learth/terrarium/olympus/client/components/textbox/TextBox;"))
    private static String covenshexpatcher$translatePlaceholder(String text) {
        return HeraclesText.resolveLabel(text);
    }

    @ModifyArg(method = {"*", "<init>"}, require = 0,
            at = @At(value = "INVOKE", remap = false,
                    target = "Learth/terrarium/heracles/client/components/quest/QuestError;<init>(IILjava/lang/String;)V"))
    private static String covenshexpatcher$translateQuestError(String error) {
        return HeraclesText.resolveLabel(error);
    }

    @ModifyArg(method = {"*", "<init>"}, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;nullToEmpty(Ljava/lang/String;)Lnet/minecraft/network/chat/Component;"))
    private static String covenshexpatcher$translateInputLabel(String label) {
        return HeraclesText.resolveLabel(label);
    }

    @ModifyConstant(method = "lambda$mouseClicked$4", remap = false, require = 0,
            constant = @Constant(stringValue = "⚙ Settings"))
    private static String covenshexpatcher$translateGroupSettings(String label) {
        return HeraclesText.resolveLabel(label);
    }

    @ModifyArg(method = "*", require = 0, index = 0,
            at = @At(value = "INVOKE", remap = false,
                    target = "Learth/terrarium/hermes/elements/html/HtmlParagraph;<init>(Ljava/lang/String;Learth/terrarium/hermes/api/rendering/HtmlStyle;Learth/terrarium/hermes/libs/minemark/LayoutStyle;Learth/terrarium/hermes/libs/minemark/elements/Element;Ljava/lang/String;Lorg/xml/sax/Attributes;)V"))
    private static String covenshexpatcher$translateTutorialError(String message) {
        String prefix = "Error parsing tutorial text\n";
        if (!message.startsWith(prefix)) return message;
        return HeraclesText.text("tutorial_parse_error", prefix + "%s", message.substring(prefix.length())).getString();
    }
}
