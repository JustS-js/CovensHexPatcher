package fun.justs.scriptorledger;

import com.github.quiltservertools.ledger.Ledger;
import com.github.quiltservertools.ledger.actions.*;
import com.github.quiltservertools.ledger.utility.NbtUtils;
import com.google.gson.*;
import com.ssblur.scriptor.api.word.*;
import com.ssblur.scriptor.helpers.targetable.*;
import com.ssblur.scriptor.registry.words.WordRegistry;
import com.ssblur.scriptor.word.Spell;
import com.ssblur.scriptor.network.server.TraceNetwork;
import com.ssblur.scriptor.entity.ScriptorProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class Audit {
    private Audit() {}
    private static final ThreadLocal<Origin> INTENT = new ThreadLocal<>();
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> EMITTING = ThreadLocal.withInitial(() -> false);
    private static final AtomicInteger ERRORS = new AtomicInteger();
    public static Origin intent() { return INTENT.get(); }
    public static Scope current() { return CURRENT.get(); }

    public static final class Intent implements AutoCloseable {
        private final Origin previous;
        public Intent(Targetable caster) {
            previous = INTENT.get();
            Origin origin = Origin.resolve(caster);
            Origin.tag(caster, origin);
            INTENT.set(origin);
        }
        public Intent(Origin origin) { previous = INTENT.get(); INTENT.set(origin); }
        @Override public void close() { if (previous == null) INTENT.remove(); else INTENT.set(previous); }
    }
    public static String wordKey(Word word) {
        String key = WordRegistry.INSTANCE.getKey(word);
        if (key == null) return "scriptor:unknown";
        if (!key.contains(":")) key = "scriptor:" + key;
        return ResourceLocation.tryParse(key) == null ? "scriptor:unknown" : key;
    }
    private static JsonArray position(BlockPos p) {
        JsonArray a = new JsonArray(); a.add(p.getX()); a.add(p.getY()); a.add(p.getZ()); return a;
    }
    private static JsonObject details(Provenance provenance, String phase) {
        Origin origin = provenance.origin();
        JsonObject j = new JsonObject();
        j.addProperty("version", 1); j.addProperty("event_id", provenance.castId().toString());
        j.addProperty("phase", phase); j.addProperty("action", provenance.action());
        j.addProperty("caster_kind", origin.playerId() == null ? "automation" : "player");
        if (origin.playerId() != null) j.addProperty("caster_uuid", origin.playerId().toString());
        j.addProperty("caster_name", origin.name()); j.addProperty("caster_world", origin.world().toString());
        j.add("caster_pos", position(origin.pos()));
        return j;
    }
    private static void source(ActionType action, Origin origin) {
        action.setSourceName("scriptor");
        action.setSourceProfile(origin.profile());
    }
    private static CastAction castRecord(Provenance provenance, Targetable target, JsonObject data) {
        CastAction a = new CastAction();
        a.setWorld(target.getLevel().dimension().location());
        a.setPos(target.getTargetBlockPos().immutable());
        a.setObjectIdentifier(ResourceLocation.parse(provenance.action()));
        a.setExtraData(data.toString()); source(a, provenance.origin());
        return a;
    }
    public static Provenance started(Spell spell, Subject subject, Targetable caster) {
        if (!(caster.getLevel() instanceof ServerLevel)) return null;
        try {
            Origin origin = Origin.resolve(caster);
            var partials = spell.getSpells();
            String action = partials.length == 0 ? "scriptor:unknown" : wordKey(partials[0].getAction());
            Provenance provenance = new Provenance(origin, UUID.randomUUID(), action);
            JsonObject data = details(provenance, "targeting");
            data.addProperty("subject", wordKey(subject));
            emit(castRecord(provenance, caster, data));
            return provenance;
        } catch (RuntimeException e) { error(e); return null; }
    }
    private static Provenance pending() {
        Scope scope = CURRENT.get();
        return scope != null ? scope.provenance : INTENT.get() == null ? null
            : new Provenance(INTENT.get(), UUID.randomUUID(), "scriptor:targeting");
    }
    public static TraceNetwork.TraceCallback carry(TraceNetwork.TraceCallback callback) {
        Provenance provenance = pending();
        if (provenance == null) return callback;
        return target -> {
            try (Intent ignored = new Intent(provenance.origin()); Scope scope = new Scope(provenance)) {
                callback.run(target);
            }
        };
    }
    public static boolean trackedEffect(Entity entity) {
        return entity instanceof LightningBolt || entity instanceof Projectile || entity instanceof PrimedTnt
            || entity instanceof EvokerFangs || entity instanceof ScriptorProjectile;
    }
    public static void spawned(Entity entity) {
        Scope scope = CURRENT.get();
        if (scope == null && INTENT.get() == null) return;
        if (!trackedEffect(entity)) return;
        Provenance provenance = scope == null ? null : scope.provenance;
        if (provenance == null && INTENT.get() != null) {
            provenance = new Provenance(INTENT.get(), UUID.randomUUID(), "scriptor:targeting");
        }
        if (provenance != null) ((TaggedEntity) entity).scriptorledger$provenance(provenance);
    }
    /** Only caller-generated block events and related native events get relabelled. */
    public static void nativeAction(ActionType action) {
        if (EMITTING.get()) return;
        Scope scope = CURRENT.get();
        if (scope == null || action instanceof CastAction) return;
        source(action, scope.provenance.origin());
        markLogged(action);
        // Native extraData is NBT required by Ledger rollback: never replace it with JSON.
    }
    private static void markLogged(ActionType action) {
        if (!action.getIdentifier().startsWith("block-")) return;
        Key key = new Key(action.getWorld(), action.getPos().immutable());
        for (Scope scope = CURRENT.get(); scope != null; scope = scope.previous) scope.nativeBlocks.add(key);
    }
    private static void emit(ActionType action) {
        boolean previous = EMITTING.get();
        EMITTING.set(true);
        try { Ledger.getApi().logAction(action); }
        catch (RuntimeException e) { error(e); }
        finally { if (previous) EMITTING.set(true); else EMITTING.remove(); }
    }
    public static void error(RuntimeException e) {
        int n = ERRORS.incrementAndGet();
        if (n == 1 || (n & (n - 1)) == 0) ScriptorLedger.LOG.error("Ledger audit failure (count={}); magic was not cancelled", n, e);
    }
    public record Key(ResourceLocation world, BlockPos pos) {}
    private static final class Delta {
        final BlockState before;
        final String nbt;
        BlockState after;
        Delta(BlockState before, String nbt) { this.before = before; this.after = before; this.nbt = nbt; }
    }
    public static final class Scope implements AutoCloseable {
        private final Scope previous;
        public final Provenance provenance;
        private final Map<Key, Delta> changes = new LinkedHashMap<>();
        private final Set<Key> nativeBlocks = new HashSet<>();
        private final Targetable target;
        private final JsonObject data;
        private boolean returned;
        private boolean closed;
        public Scope(Action action, Targetable caster, Targetable target, Descriptor[] descriptors, List<String> spellData) {
            this.previous = CURRENT.get();
            this.provenance = new Provenance(Origin.resolve(caster), UUID.randomUUID(), wordKey(action));
            this.target = target;
            this.data = details(provenance, "applied");
            data.addProperty("action_class", action.getClass().getName());
            data.add("target_pos", position(target.getTargetBlockPos()));
            data.addProperty("target_world", target.getLevel().dimension().location().toString());
            if (target instanceof EntityTargetable entity) {
                data.addProperty("target_entity", entity.getTargetEntity().getUUID().toString());
                data.addProperty("target_type", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getTargetEntity().getType()).toString());
            }
            JsonArray words = new JsonArray();
            for (int i = 0; i < Math.min(64, descriptors.length); i++) words.add(wordKey(descriptors[i]));
            data.add("descriptors", words);
            JsonArray text = new JsonArray();
            for (int i = 0; i < Math.min(16, spellData.size()); i++) {
                String line = spellData.get(i); text.add(line.substring(0, Math.min(256, line.length())));
            }
            data.add("spell_data", text);
            CURRENT.set(this);
        }
        /** Secondary ticks retain the original actor but do not pretend to cast again. */
        public Scope(Provenance provenance) {
            this.previous = CURRENT.get(); this.provenance = provenance;
            this.target = null; this.data = null;
            CURRENT.set(this);
        }
        public void returned() { returned = true; }
        public void before(ServerLevel level, BlockPos pos) {
            Key key = new Key(level.dimension().location(), pos.immutable());
            if (changes.containsKey(key)) return;
            BlockState old = level.getBlockState(pos);
            BlockEntity entity = level.getBlockEntity(pos);
            String nbt = entity == null ? null : entity.saveWithoutMetadata(level.registryAccess()).toString();
            changes.put(key, new Delta(old, nbt));
        }
        public void after(ServerLevel level, BlockPos pos) {
            Delta delta = changes.get(new Key(level.dimension().location(), pos));
            if (delta != null) delta.after = level.getBlockState(pos);
        }
        @Override public void close() {
            if (closed) return;
            closed = true;
            if (previous == null) CURRENT.remove(); else CURRENT.set(previous);
            try {
                for (var entry : changes.entrySet()) {
                    Key key = entry.getKey(); Delta d = entry.getValue();
                    if (d.before == d.after || nativeBlocks.contains(key)) continue;
                    BlockChangeActionType a = d.before.isAir() ? new BlockPlaceActionType()
                        : d.after.isAir() ? new BlockBreakActionType() : new BlockChangeActionType();
                    a.setWorld(key.world()); a.setPos(key.pos());
                    a.setOldObjectIdentifier(BuiltInRegistries.BLOCK.getKey(d.before.getBlock()));
                    a.setObjectIdentifier(BuiltInRegistries.BLOCK.getKey(d.after.getBlock()));
                    CompoundTag oldProperties = NbtUtils.INSTANCE.blockStateToProperties(d.before);
                    CompoundTag newProperties = NbtUtils.INSTANCE.blockStateToProperties(d.after);
                    a.setOldObjectState(oldProperties == null ? null : oldProperties.toString());
                    a.setObjectState(newProperties == null ? null : newProperties.toString());
                    a.setExtraData(d.nbt); source(a, provenance.origin());
                    markLogged(a); emit(a);
                }
                if (target != null) {
                    data.addProperty("result", returned ? "returned" : "threw");
                    data.addProperty("changed_positions", changes.values().stream().filter(d -> d.before != d.after).count());
                    emit(castRecord(provenance, target, data));
                }
            } catch (RuntimeException e) { error(e); }
        }
    }
}
