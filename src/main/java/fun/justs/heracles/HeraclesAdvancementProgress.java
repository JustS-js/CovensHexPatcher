package fun.justs.heracles;

import earth.terrarium.heracles.api.events.HeraclesEvents;
import earth.terrarium.heracles.api.quests.Quest;
import earth.terrarium.heracles.api.tasks.QuestTask;
import earth.terrarium.heracles.api.tasks.defaults.AdvancementTask;
import earth.terrarium.heracles.api.tasks.defaults.CompositeTask;
import earth.terrarium.heracles.api.teams.TeamProviders;
import earth.terrarium.heracles.common.handlers.progress.QuestProgress;
import earth.terrarium.heracles.common.handlers.progress.QuestProgressHandler;
import earth.terrarium.heracles.common.handlers.quests.QuestHandler;
import earth.terrarium.heracles.mixins.common.PlayerAdvancementAccessor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class HeraclesAdvancementProgress {
    private static final Map<MinecraftServer, Set<UUID>> PENDING = new HashMap<>();

    private HeraclesAdvancementProgress() {}

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> enqueue(server, handler.player.getUUID()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    enqueue(server, player.getUUID());
                }
            }
        });
        HeraclesEvents.QuestCompleteListener.register(event -> {
            ServerPlayer player = event.player();
            enqueue(player.server, player.getUUID());
            if (!event.quest().settings().individualProgress()) {
                for (UUID member : TeamProviders.getMembers(player)) {
                    enqueue(player.server, member);
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(HeraclesAdvancementProgress::processPending);
        ServerLifecycleEvents.SERVER_STOPPED.register(PENDING::remove);
    }

    private static void enqueue(MinecraftServer server, UUID player) {
        PENDING.computeIfAbsent(server, ignored -> new LinkedHashSet<>()).add(player);
    }

    private static void processPending(MinecraftServer server) {
        // Heracles fires its completion event before refreshing its list of available quests.
        var pending = PENDING.remove(server);
        if (pending == null) return;
        for (UUID id : pending) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null) reconcile(player);
        }
    }

    private static void reconcile(ServerPlayer player) {
        var progress = QuestProgressHandler.getProgress(player.server, player.getUUID());
        var seen = new LinkedHashSet<>(progress.completableQuests().getQuests(progress));
        var available = new ArrayDeque<>(seen);
        Set<String> changed = new LinkedHashSet<>();

        while (!available.isEmpty()) {
            String id = available.removeFirst();
            Quest quest = QuestHandler.get(id);
            if (quest == null || progress.isComplete(id)) continue;

            QuestProgress questProgress = progress.getProgress(id);
            boolean advanced = false;
            for (var task : quest.tasks().values()) {
                if (task.isCompatibleWith(AdvancementTask.TYPE)) {
                    advanced |= reconcileTask(task, questProgress, player);
                }
            }
            if (!advanced) continue;

            changed.add(id);
            progress.sendOutQuestChanged(id, quest, questProgress, player);
            if (questProgress.isComplete()) {
                for (String unlocked : progress.completableQuests().getQuests(progress)) {
                    if (seen.add(unlocked)) available.addLast(unlocked);
                }
            }
        }
        if (!changed.isEmpty()) QuestProgressHandler.sync(player, changed);
    }

    @SuppressWarnings("unchecked")
    private static <S extends Tag> boolean reconcileTask(QuestTask<?, S, ?> task, QuestProgress quest, ServerPlayer player) {
        var state = quest.getTask(task);
        if (state.isComplete()) return false;

        Tag updated = credit(task, state.progress(), player);
        if (updated == state.progress()) return false;
        state.setProgress((S) updated);
        state.updateComplete(task);
        return true;
    }

    private static Tag credit(QuestTask<?, ?, ?> task, Tag state, ServerPlayer player) {
        if (task instanceof AdvancementTask advancement && state instanceof NumericTag numeric) {
            if (advancement.getProgress(numeric) >= 1) return state;
            var earned = ((PlayerAdvancementAccessor) player.getAdvancements()).progress();
            for (var id : advancement.advancements()) {
                var holder = player.server.getAdvancements().get(id);
                if (holder == null) continue;
                // Minecraft keys this map by AdvancementHolder, even though Heracles' accessor says Advancement.
                AdvancementProgress previous = earned.get(holder);
                if (previous != null && previous.isDone()) {
                    return advancement.test(AdvancementTask.TYPE, numeric, holder);
                }
            }
        } else if (task instanceof CompositeTask composite && state instanceof CollectionTag<?> list) {
            return CompositeAdvancementProgress.update(composite, list, (child, current) ->
                    child.isCompatibleWith(AdvancementTask.TYPE) ? credit(child, current, player) : current);
        }
        return state;
    }
}
