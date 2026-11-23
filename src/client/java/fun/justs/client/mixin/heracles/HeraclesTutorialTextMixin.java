package fun.justs.client.mixin.heracles;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fun.justs.heracles.HeraclesText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "earth.terrarium.heracles.client.handlers.QuestTutorial", remap = false)
public abstract class HeraclesTutorialTextMixin {
    @Shadow private static String tutorialText;

    @Unique private static String covenshexpatcher$defaultTutorial;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void covenshexpatcher$captureDefaultTutorial(CallbackInfo callback) {
        covenshexpatcher$defaultTutorial = tutorialText;
    }

    @ModifyReturnValue(method = "tutorialText", at = @At("RETURN"))
    private static String covenshexpatcher$translateDefaultTutorial(String html) {
        if (!html.equals(covenshexpatcher$defaultTutorial)) return html;
        return HeraclesText.text("default_tutorial", html).getString();
    }
}
