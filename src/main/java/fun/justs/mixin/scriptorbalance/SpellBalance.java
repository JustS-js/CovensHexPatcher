package fun.justs.mixin.scriptorbalance;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.ssblur.scriptor.api.word.Descriptor;
import com.ssblur.scriptor.helpers.targetable.EntityTargetable;
import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.word.PartialSpell;
import com.ssblur.scriptor.word.Spell;
import com.ssblur.scriptor.registry.words.Actions;
import fun.justs.scriptorbalance.BalanceSettings;
import fun.justs.scriptorbalance.GlobalWorldSpellCooldown;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Mixin(value = Spell.class, remap = false)
public abstract class SpellBalance {
    @Shadow @Final private PartialSpell[] spells;

    @Unique
    private PartialSpell[] covenshexpatcher$filteredSpells() {
        Map<Descriptor, Integer> counts = new HashMap<>();
        PartialSpell[] filtered = new PartialSpell[spells.length];
        int limit = BalanceSettings.DESCRIPTOR_LIMIT;
        for (int i = 0; i < spells.length; i++) {
            var seen = new HashSet<Descriptor>();
            var descriptors = new ArrayList<Descriptor>();
            for (Descriptor descriptor : spells[i].getDescriptors()) {
                if (descriptor == null) {
                    descriptors.add(null);
                    continue;
                }
                int count = counts.merge(descriptor, 1, Integer::sum);
                if ((limit == 0 || count <= limit) && (descriptor.allowsDuplicates() || seen.add(descriptor))) {
                    descriptors.add(descriptor);
                }
            }
            filtered[i] = new PartialSpell(spells[i].getAction(), descriptors.toArray(Descriptor[]::new));
        }
        return filtered;
    }

    @ModifyExpressionValue(
        method = {"castOnTargets", "cast(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)V", "words", "deduplicatedDescriptorsForSubjects"},
        at = @At(value = "FIELD", target = "Lcom/ssblur/scriptor/word/Spell;spells:[Lcom/ssblur/scriptor/word/PartialSpell;")
    )
    private PartialSpell[] covenshexpatcher$limitDescriptors(PartialSpell[] original) {
        return covenshexpatcher$filteredSpells();
    }

    @ModifyReturnValue(method = "cost", at = @At("RETURN"))
    private double covenshexpatcher$chargeExcess(double original) {
        int limit = BalanceSettings.DESCRIPTOR_LIMIT;
        if (limit == 0) return original;
        Map<Descriptor, Integer> counts = new HashMap<>();
        double extra = 0;
        for (PartialSpell partial : spells) {
            for (Descriptor descriptor : partial.getDescriptors()) {
                if (descriptor != null && counts.merge(descriptor, 1, Integer::sum) > limit) {
                    extra += Math.max(BalanceSettings.EXCESS_MIN_COST,
                        Math.abs(descriptor.cost().cost()) * BalanceSettings.EXCESS_MULTIPLIER);
                }
            }
        }
        return original + extra;
    }

    @Unique
    private boolean covenshexpatcher$worldMagic() {
        for (PartialSpell partial : spells) {
            if (partial.getAction() == Actions.INSTANCE.getTIME() || partial.getAction() == Actions.INSTANCE.getRAIN()) return true;
        }
        return false;
    }

    @Unique
    private boolean covenshexpatcher$blocked(Targetable caster, boolean acquire) {
        if (!covenshexpatcher$worldMagic() || !(caster.getLevel() instanceof ServerLevel level)) return false;
        long remaining = acquire ? GlobalWorldSpellCooldown.tryAcquire(level) : GlobalWorldSpellCooldown.remaining(level);
        if (remaining <= 0) return false;
        if (caster instanceof EntityTargetable entity && entity.getTargetEntity() instanceof Player player) {
            player.sendSystemMessage(Component.translatable("extra.scriptor.world_magic_cooldown", (remaining + 19) / 20));
        }
        return true;
    }

    @Inject(method = "cast(Lcom/ssblur/scriptor/helpers/targetable/Targetable;)V", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkCooldown(Targetable caster, CallbackInfo callback) {
        if (covenshexpatcher$blocked(caster, false)) callback.cancel();
    }

    @Inject(method = "castOnTargets", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkTargets(Targetable caster, List<Targetable> targets, boolean hooks, CallbackInfo callback) {
        if (covenshexpatcher$blocked(caster, false)) callback.cancel();
    }

    @Inject(method = "castOnTargets", at = @At(value = "FIELD",
        target = "Lcom/ssblur/scriptor/word/Spell;spells:[Lcom/ssblur/scriptor/word/PartialSpell;", ordinal = 2),
        cancellable = true)
    private void covenshexpatcher$acquireCooldown(Targetable caster, List<Targetable> targets, boolean hooks, CallbackInfo callback) {
        if (targets.isEmpty() || covenshexpatcher$blocked(caster, true)) callback.cancel();
    }
}
