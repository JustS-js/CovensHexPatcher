package fun.justs.mixin.heracles;

import earth.terrarium.heracles.api.tasks.QuestTask;
import earth.terrarium.heracles.api.tasks.QuestTaskType;
import earth.terrarium.heracles.api.tasks.defaults.CompositeTask;
import fun.justs.heracles.CompositeAdvancementProgress;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "earth.terrarium.heracles.api.tasks.defaults.CompositeTask", remap = false)
public abstract class CompositeTaskMixin {
    /**
     * @author Coven's Hex
     * @reason Keep the original slot index when a child is skipped and keep mixed numeric progress serializable.
     */
    @Overwrite(remap = false)
    @SuppressWarnings("unchecked")
    public CollectionTag<Tag> test(QuestTaskType<?> type, CollectionTag<Tag> progress, Object input) {
        var task = (CompositeTask) (Object) this;
        return (CollectionTag<Tag>) CompositeAdvancementProgress.update(task, progress, (child, current) ->
                child.isCompatibleWith(type) ? ((QuestTask<Object, Tag, ?>) child).test(type, current, input) : current);
    }
}
