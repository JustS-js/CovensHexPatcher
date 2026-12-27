package fun.justs.mixin.scriptorledger;

import fun.justs.scriptorledger.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Entity.class)
public abstract class EntityMixin implements TaggedEntity {
    @Unique private Provenance scriptorledger$provenance;
    @Override public Provenance scriptorledger$provenance() { return scriptorledger$provenance; }
    @Override public void scriptorledger$provenance(Provenance provenance) { scriptorledger$provenance = provenance; }
    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void scriptorledger$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (scriptorledger$provenance != null) cir.getReturnValue().put("scriptor_ledger:origin", scriptorledger$provenance.save());
    }
    @Inject(method = "load", at = @At("RETURN"))
    private void scriptorledger$load(CompoundTag tag, CallbackInfo ci) {
        scriptorledger$provenance = tag.contains("scriptor_ledger:origin", Tag.TAG_COMPOUND)
            ? Provenance.load(tag.getCompound("scriptor_ledger:origin")) : null;
    }
}
