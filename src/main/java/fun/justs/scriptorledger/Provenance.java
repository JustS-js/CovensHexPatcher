package fun.justs.scriptorledger;

import net.minecraft.nbt.CompoundTag;
import java.util.UUID;

public record Provenance(Origin origin, UUID castId, String action) {
    public CompoundTag save() {
        CompoundTag n = new CompoundTag();
        n.putInt("version", 1); n.put("origin", origin.save());
        n.putUUID("cast", castId); n.putString("action", action);
        return n;
    }
    public static Provenance load(CompoundTag n) {
        if (n.getInt("version") != 1 || !n.hasUUID("cast")) return null;
        Origin origin = Origin.load(n.getCompound("origin"));
        String action = n.getString("action");
        return origin == null || action.length() > 128 ? null : new Provenance(origin, n.getUUID("cast"), action);
    }
}
