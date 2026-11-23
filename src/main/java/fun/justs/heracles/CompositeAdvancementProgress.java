package fun.justs.heracles;

import earth.terrarium.heracles.api.tasks.QuestTask;
import earth.terrarium.heracles.api.tasks.defaults.CompositeTask;
import earth.terrarium.heracles.api.tasks.storage.TaskStorage;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

import java.util.List;
import java.util.function.BiFunction;

public final class CompositeAdvancementProgress {
    private CompositeAdvancementProgress() {}

    public static CollectionTag<Tag> mixedNumericDefaults(List<? extends TaskStorage<?, ?>> storages) {
        var defaults = storages.stream().map(TaskStorage::createDefault).toList();
        if (defaults.stream().anyMatch(tag -> !(tag instanceof NumericTag))) return null;
        if (defaults.stream().map(Tag::getId).distinct().count() < 2) return null;

        ListTag progress = new ListTag();
        for (var value : defaults) progress.add(IntTag.valueOf(((NumericTag) value).getAsInt()));
        return progress;
    }

    public static CollectionTag<?> update(CompositeTask composite, CollectionTag<?> progress,
            BiFunction<QuestTask<?, ?, ?>, Tag, Tag> update) {
        var tasks = List.copyOf(composite.tasks().values());
        CollectionTag<?> result = restoreMissingNumericSlots(tasks, progress);
        for (int index = 0; index < Math.min(tasks.size(), result.size()); index++) {
            Tag current = result.get(index);
            Tag next = update.apply(tasks.get(index), current);
            if (next.equals(current)) continue;

            if (current instanceof IntTag && next instanceof NumericTag numeric) {
                next = IntTag.valueOf(numeric.getAsInt());
            }
            if (result == progress) result = (CollectionTag<?>) progress.copy();
            result.setTag(index, next);
        }
        return result;
    }

    private static CollectionTag<?> restoreMissingNumericSlots(List<QuestTask<?, ?, ?>> tasks, CollectionTag<?> progress) {
        if (progress.size() == tasks.size()) return progress;
        var storages = tasks.stream().map(QuestTask::storage).toList();
        var restored = mixedNumericDefaults(storages);
        if (restored == null) return progress;
        if (progress.isEmpty()) return restored;

        // Older Heracles lists could only keep entries matching their first NBT type.
        byte storedType = progress.getFirst().getId();
        int storedIndex = 0;
        for (int index = 0; index < storages.size() && storedIndex < progress.size(); index++) {
            if (storages.get(index).createDefault().getId() == storedType
                    && progress.get(storedIndex++) instanceof NumericTag saved) {
                restored.set(index, IntTag.valueOf(saved.getAsInt()));
            }
        }
        return restored;
    }
}
