package fun.justs.scriptorledger;

import com.mojang.authlib.GameProfile;
import com.ssblur.scriptor.helpers.targetable.EntityTargetable;
import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.blockentity.RuneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import java.util.UUID;

/** Immutable attribution, never a live player reference or a guess from proximity. */
public record Origin(UUID playerId, String name, ResourceLocation world, BlockPos pos) {
    public static Origin resolve(Targetable caster) {
        Origin intent = Audit.intent();
        if (intent != null) return intent;
        Audit.Scope effect = Audit.current();
        if (effect != null) return effect.provenance.origin();
        Origin tagged = ((TaggedTarget) caster).scriptorledger$origin();
        if (tagged != null) return tagged;
        if (caster instanceof EntityTargetable entity && entity.getTargetEntity() instanceof ServerPlayer player) {
            return new Origin(player.getUUID(), player.getGameProfile().getName(),
                player.level().dimension().location(), player.blockPosition().immutable());
        }
        if (caster.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()
                && level.hasChunkAt(caster.getTargetBlockPos())
                && level.getBlockEntity(caster.getTargetBlockPos()) instanceof RuneBlockEntity rune) {
            GameProfile owner = rune.getOwner() instanceof ServerPlayer p ? p.getGameProfile()
                : rune.getOwnerUUID() == null ? null
                : level.getServer().getProfileCache().get(rune.getOwnerUUID()).orElse(null);
            if (owner != null) return new Origin(owner.getId(), owner.getName(),
                level.dimension().location(), caster.getTargetBlockPos().immutable());
        }
        return new Origin(null, "automation", caster.getLevel().dimension().location(), caster.getTargetBlockPos().immutable());
    }
    public GameProfile profile() { return playerId == null ? null : new GameProfile(playerId, name); }
    public static void tag(Targetable target, Origin origin) {
        if (target == null) return;
        ((TaggedTarget) target).scriptorledger$origin(origin);
        Targetable end = target.getFinalTargetable();
        if (end != null && end != target) ((TaggedTarget) end).scriptorledger$origin(origin);
    }
    public CompoundTag save() {
        CompoundTag n = new CompoundTag();
        if (playerId != null) n.putUUID("player", playerId);
        n.putString("name", name); n.putString("world", world.toString());
        n.putInt("x", pos.getX()); n.putInt("y", pos.getY()); n.putInt("z", pos.getZ());
        return n;
    }
    public static Origin load(CompoundTag n) {
        ResourceLocation world = ResourceLocation.tryParse(n.getString("world"));
        if (world == null) return null;
        UUID id = n.hasUUID("player") ? n.getUUID("player") : null;
        String name = n.getString("name");
        if (name.length() > 64 || (id != null && name.isBlank())) return null;
        return new Origin(id, name, world, new BlockPos(n.getInt("x"), n.getInt("y"), n.getInt("z")));
    }
}
