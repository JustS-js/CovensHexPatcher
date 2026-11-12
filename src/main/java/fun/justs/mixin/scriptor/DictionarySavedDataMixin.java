package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.data.saved_data.DictionarySavedData;
import com.ssblur.scriptor.word.Spell;
import fun.justs.scriptor.ScriptorGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DictionarySavedData.class, remap = false)
public class DictionarySavedDataMixin {
    @Inject(method = "parse(Ljava/lang/String;)Lcom/ssblur/scriptor/word/Spell;", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$limitComplexity(String text, CallbackInfoReturnable<Spell> cir) {
        if (ScriptorGuard.spellTooComplex(text, (DictionarySavedData) (Object) this)) cir.setReturnValue(null);
    }
}
