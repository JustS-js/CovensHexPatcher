package fun.justs.naturalistperf;

import java.util.*;

/** Mutable 16x16 X/Z broad phase. Owns no global state and invokes no user callbacks. */
public final class SpatialIndex<T> {
    private static final long MAX_PART_CELLS = 256;
    private static final long MAX_QUERY_CELLS = 4096;
    private final IdentityHashMap<T, Entry<T>> entries = new IdentityHashMap<>();
    private final Map<Long, Set<Entry<T>>> cells = new HashMap<>();
    private final Set<Entry<T>> overflow = Collections.newSetFromMap(new IdentityHashMap<>());
    private long serial;

    public record Bounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        public boolean intersects(Bounds b) {
            return minX < b.maxX && maxX > b.minX && minY < b.maxY && maxY > b.minY
                && minZ < b.maxZ && maxZ > b.minZ;
        }
        boolean finite() {
            return Double.isFinite(minX) && Double.isFinite(minY) && Double.isFinite(minZ)
                && Double.isFinite(maxX) && Double.isFinite(maxY) && Double.isFinite(maxZ)
                && minX <= maxX && minY <= maxY && minZ <= maxZ;
        }
    }
    private record Range(int x0, int z0, int x1, int z1, boolean fallback) {}
    private static final class Entry<T> {
        final T value;
        Bounds bounds;
        Range range;
        long seen;
        Entry(T value) { this.value = value; }
    }
    private static int cell(double v) { return (int) Math.floor(v / 16.0); }
    private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }
    private static Range range(Bounds b, long limit) {
        int x0 = cell(b.minX), z0 = cell(b.minZ), x1 = cell(b.maxX), z1 = cell(b.maxZ);
        long nx = (long) x1 - x0 + 1, nz = (long) z1 - z0 + 1;
        // Division avoids overflow for extreme query coordinates.
        boolean fallback = !b.finite() || nx <= 0 || nz <= 0 || nx > limit || nz > limit / nx;
        return new Range(x0, z0, x1, z1, fallback);
    }
    public int size() { return entries.size(); }
    public int cellCount() { return cells.size(); }
    public boolean contains(T value) { return entries.containsKey(value); }

    public void add(T value, Bounds bounds) {
        Entry<T> entry = entries.get(value);
        if (entry == null) {
            entry = new Entry<>(value);
            entries.put(value, entry);
        }
        update(entry, bounds);
    }
    public void updateIfPresent(T value, Bounds bounds) {
        Entry<T> entry = entries.get(value);
        if (entry != null) update(entry, bounds);
    }
    private void update(Entry<T> entry, Bounds bounds) {
        Range next = range(bounds, MAX_PART_CELLS);
        entry.bounds = bounds;
        if (next.equals(entry.range)) return;
        unlink(entry);
        entry.range = next;
        if (next.fallback) { overflow.add(entry); return; }
        for (long x = next.x0; x <= next.x1; x++) {
            for (long z = next.z0; z <= next.z1; z++) {
                cells.computeIfAbsent(key((int) x, (int) z), k ->
                    Collections.newSetFromMap(new IdentityHashMap<>())).add(entry);
            }
        }
    }
    public void remove(T value) {
        Entry<T> entry = entries.remove(value);
        if (entry != null) unlink(entry);
    }
    private void unlink(Entry<T> entry) {
        Range old = entry.range;
        if (old == null) return;
        if (old.fallback) { overflow.remove(entry); return; }
        for (long x = old.x0; x <= old.x1; x++) {
            for (long z = old.z0; z <= old.z1; z++) {
                long key = key((int) x, (int) z);
                Set<Entry<T>> bucket = cells.get(key);
                bucket.remove(entry);
                if (bucket.isEmpty()) cells.remove(key);
            }
        }
    }
    /** Snapshot first, so nested predicates and movement cannot corrupt query deduplication. */
    public List<T> query(Bounds bounds) {
        Range range = range(bounds, MAX_QUERY_CELLS);
        if (range.fallback) {
            List<T> result = new ArrayList<>();
            for (Entry<T> entry : entries.values()) {
                if (entry.bounds.intersects(bounds)) result.add(entry.value);
            }
            return result;
        }
        if (++serial == 0) {
            for (Entry<T> entry : entries.values()) entry.seen = 0;
            serial = 1;
        }
        List<T> result = new ArrayList<>();
        for (long x = range.x0; x <= range.x1; x++) {
            for (long z = range.z0; z <= range.z1; z++) {
                Set<Entry<T>> bucket = cells.get(key((int) x, (int) z));
                if (bucket != null) for (Entry<T> entry : bucket) collect(entry, bounds, result);
            }
        }
        for (Entry<T> entry : overflow) collect(entry, bounds, result);
        return result;
    }
    private void collect(Entry<T> entry, Bounds bounds, List<T> result) {
        if (entry.seen == serial) return;
        entry.seen = serial;
        if (entry.bounds.intersects(bounds)) result.add(entry.value);
    }
}
