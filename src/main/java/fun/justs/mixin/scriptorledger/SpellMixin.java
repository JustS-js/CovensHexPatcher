package fun.justs.mixin.scriptorledger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.ssblur.scriptor.api.word.*;
import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.word.Spell;
import com.ssblur.scriptor.word.descriptor.focus.FocusDescriptor;
import fun.justs.scriptorledger.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(value = Spell.class, remap = false)
public abstract class SpellMixin {
    @WrapMethod(method = "cast(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)V")
    private void scriptorledger$intent(Targetable caster, Operation<Void> original) {
        try (Audit.Intent ignored = new Audit.Intent(caster)) { original.call(caster); }
    }
    @WrapMethod(method = "castOnTargets")
    private void scriptorledger$targets(Targetable caster, List<Targetable> targets, boolean hooks, Operation<Void> original) {
        try (Audit.Intent ignored = new Audit.Intent(caster)) { original.call(caster, targets, hooks); }
    }
    @WrapOperation(method = {"cast(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)V", "castOnTargets"},
        at = @At(value = "INVOKE", target = "Lcom/ssblur/scriptor/word/descriptor/focus/FocusDescriptor;modifyFocus(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)Lcom/ssblur/scriptor/helpers/targetable/Targetable;"))
    private Targetable scriptorledger$focus(FocusDescriptor descriptor, Targetable caster, Operation<Targetable> original) {
        Origin origin = Origin.resolve(caster);
        Targetable focused = original.call(descriptor, caster);
        Origin.tag(focused, origin);
        return focused;
    }
    @WrapOperation(method = "cast(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)V",
        at = @At(value = "INVOKE", target = "Lcom/ssblur/scriptor/api/word/Subject;getTargets(Lcom/ssblur/scriptor/helpers/targetable/Targetable;Lcom/ssblur/scriptor/word/Spell;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<List<Targetable>> scriptorledger$start(Subject subject, Targetable caster, Spell spell,
            Operation<CompletableFuture<List<Targetable>>> original) {
        Origin.tag(caster, Origin.resolve(caster));
        Provenance provenance = Audit.started(spell, subject, caster);
        if (provenance == null) return original.call(subject, caster, spell);
        try (Audit.Scope ignored = new Audit.Scope(provenance)) {
            return original.call(subject, caster, spell);
        }
    }
    @WrapOperation(method = "castOnTargets", at = @At(value = "INVOKE",
        target = "Lcom/ssblur/scriptor/api/word/Action;apply(Lcom/ssblur/scriptor/helpers/targetable/Targetable;Lcom/ssblur/scriptor/helpers/targetable/Targetable;[Lcom/ssblur/scriptor/api/word/Descriptor;Ljava/util/List;)V"))
    private void scriptorledger$apply(Action action, Targetable caster, Targetable target, Descriptor[] descriptors,
            List<String> data, Operation<Void> original) {
        if (caster.getLevel().isClientSide) { original.call(action, caster, target, descriptors, data); return; }
        Audit.Scope scope;
        try { scope = new Audit.Scope(action, caster, target, descriptors, data); }
        catch (RuntimeException e) { Audit.error(e); original.call(action, caster, target, descriptors, data); return; }
        try (scope) {
            original.call(action, caster, target, descriptors, data);
            scope.returned();
        }
    }
}
