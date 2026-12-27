package fun.justs.yagmpos;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import fun.justs.mixin.yagmpos.FallingGraveAccessor;
import fun.justs.mixin.yagmpos.GravesAccessor;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import it.hurts.sskirillss.yagm.data.gravedata.GraveDataManager;
import it.hurts.sskirillss.yagm.entity.FallingGraveEntity;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class GravePositions {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm 'UTC'").withZone(ZoneOffset.UTC);
    private static final int PAGE_SIZE = 10;
    public record Grave(UUID id, String dimension, BlockPos pos, long deathTime, boolean falling) {}
    private GravePositions() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("yagm")
            .requires(s -> s.isPlayer() || s.hasPermission(2))
            .then(Commands.literal("restore").requires(s -> s.hasPermission(2)))
            .then(Commands.literal("pos").requires(CommandSourceStack::isPlayer)
                .executes(c -> show(c.getSource(), null))
                .then(Commands.argument("выбор", StringArgumentType.word())
                    .suggests((c, b) -> {
                        ServerPlayer player = c.getSource().getPlayerOrException();
                        for (Grave grave : find(player)) {
                            if (SharedSuggestionProvider.matchesSubStr(b.getRemaining(), grave.id().toString())) {
                                b.suggest(grave.id().toString(), Component.literal(describe(grave)));
                            }
                        }
                        return b.buildFuture();
                    })
                    .executes(c -> show(c.getSource(), StringArgumentType.getString(c, "выбор"))))));
    }

    /** Only authoritative live records, never the historical restore journal.
     * All access happens on the server thread; no chunk is loaded or generated.
     */
    public static List<Grave> find(ServerPlayer player) {
        UUID owner = player.getUUID();
        List<Grave> result = new ArrayList<>();
        for (ServerLevel level : player.getServer().getAllLevels()) {
            GraveDataManager manager = GraveDataManager.get(level);
            Map<UUID, Grave> dimension = new HashMap<>();
            for (var entry : ((GravesAccessor) manager).yagmpos$graves().entrySet()) {
                UUID id = entry.getKey();
                CompoundTag tag = entry.getValue();
                if (!tag.hasUUID("PlayerUuid") || !owner.equals(tag.getUUID("PlayerUuid"))
                    || manager.isRestoreKeyConsumed(id) || !tag.contains("BlockPos", 4)) continue;
                BlockPos pos = BlockPos.of(tag.getLong("BlockPos"));
                // If already loaded, reject stale records and opened/decorative graves.
                var chunk = level.getChunkSource().getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, false);
                if (chunk != null && (!(chunk.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave)
                    || !id.equals(grave.getGraveData().getGraveId())
                    || !owner.equals(grave.getGraveData().getOwnerUUID()))) continue;
                dimension.put(id, new Grave(id, level.dimension().location().toString(), pos, tag.getLong("DeathTime"), false));
            }
            // Falling entities carry their actual current position; manager BlockPos
            // may still point to the old placement. Their identity wins over it.
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof FallingGraveEntity) || entity.isRemoved()) continue;
                FallingGraveAccessor access = (FallingGraveAccessor) entity;
                CompoundTag tag = access.yagmpos$data();
                if (!owner.equals(access.yagmpos$owner()) || tag == null || !tag.hasUUID("Id")) continue;
                UUID id = tag.getUUID("Id");
                if (manager.isRestoreKeyConsumed(id)) continue;
                dimension.put(id, new Grave(id, level.dimension().location().toString(), entity.blockPosition(), tag.getLong("DeathTime"), true));
            }
            result.addAll(dimension.values());
        }
        result.sort(Comparator.comparingLong(Grave::deathTime).reversed()
            .thenComparing(Grave::dimension).thenComparing(g -> g.id().toString()));
        return List.copyOf(result);
    }

    public static String describe(Grave grave) {
        BlockPos p = grave.pos();
        return "X: " + p.getX() + " Y: " + p.getY() + " Z: " + p.getZ() + " — " + grave.dimension()
            + (grave.falling() ? " (падает)" : "")
            + (grave.deathTime() > 0 ? " — " + DATE.format(Instant.ofEpochMilli(grave.deathTime())) : "");
    }

    private static int show(CommandSourceStack source, String choice) throws CommandSyntaxException {
        List<Grave> graves = find(source.getPlayerOrException());
        if (graves.isEmpty()) {
            source.sendSuccess(() -> Component.literal("У вас нет текущих могил."), false);
            return 0;
        }
        if (choice != null) {
            // UUID is a stable selector even if a newer death changes list ordering.
            try {
                UUID id = UUID.fromString(choice);
                Grave grave = graves.stream().filter(g -> g.id().equals(id)).findFirst().orElse(null);
                if (grave != null) { send(source, grave); return 1; }
            } catch (IllegalArgumentException ignored) {
                try {
                    int number = Integer.parseInt(choice);
                    if (number >= 1 && number <= graves.size()) { send(source, graves.get(number - 1)); return 1; }
                } catch (NumberFormatException ignoredNumber) {}
            }
            source.sendFailure(Component.literal("Своя текущая могила не найдена. Откройте /yagm pos и выберите через Tab."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Ваши текущие могилы: " + graves.size() + ". Выбор: /yagm pos <номер или Tab>."), false);
        for (int i = 0; i < Math.min(PAGE_SIZE, graves.size()); i++) {
            int number = i + 1;
            Grave grave = graves.get(i);
            source.sendSuccess(() -> Component.literal(number + ". " + describe(grave))
                .withStyle(s -> s.withColor(ChatFormatting.AQUA)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/yagm pos " + grave.id()))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Показать координаты этой могилы")))), false);
        }
        if (graves.size() > PAGE_SIZE) {
            source.sendSuccess(() -> Component.literal("Показаны первые " + PAGE_SIZE + ". Остальные доступны по номеру или через Tab."), false);
        }
        return graves.size();
    }

    private static void send(CommandSourceStack source, Grave grave) {
        source.sendSuccess(() -> Component.literal("Ваша могила: " + describe(grave)).withStyle(ChatFormatting.AQUA), false);
    }
}
