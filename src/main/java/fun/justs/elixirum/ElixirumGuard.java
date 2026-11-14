package fun.justs.elixirum;

import dev.obscuria.elixirum.common.alchemy.elixir.ElixirHolder;

import java.util.List;

public final class ElixirumGuard {
    public static final int MAX_COLLECTION = 256;

    private ElixirumGuard() {}

    public static ElixirHolder strip(ElixirHolder holder) {
        if (holder.getName().isPresent()) holder.setName(null);
        if (holder.getDescription().isPresent()) holder.setDescription(null);
        return holder;
    }

    public static void sanitize(List<ElixirHolder> collection) {
        collection.forEach(ElixirumGuard::strip);
        while (collection.size() > MAX_COLLECTION) {
            collection.removeLast();
        }
    }
}
