package fun.justs.scriptor;

import com.ssblur.scriptor.data.components.DictionaryData;
import com.ssblur.scriptor.data.components.ScriptorDataComponents;
import com.ssblur.scriptor.data.saved_data.DictionarySavedData;
import com.ssblur.scriptor.extension.EntityCastCooldownExtension;
import com.ssblur.scriptor.helpers.LimitedBookSerializer;
import com.ssblur.scriptor.item.ScriptorTags;
import com.ssblur.scriptor.item.books.IdentifyScroll;
import com.ssblur.scriptor.item.books.SpellScroll;
import com.ssblur.scriptor.item.books.Spellbook;
import com.ssblur.scriptor.item.tools.Chalk;
import com.ssblur.scriptor.item.tools.EngravingTool;
import com.ssblur.scriptor.network.server.ScriptorNetworkC2S;
import com.ssblur.scriptor.network.server.TraceNetwork;
import com.ssblur.scriptor.network.server.WritingTableNetwork;
import com.ssblur.scriptor.screen.menu.WritingTableMenu;
import com.ssblur.scriptor.word.Spell;
import com.ssblur.scriptor.word.subject.HitSubject;
import com.ssblur.unfocused.network.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;


public final class ScriptorGuard {
    public static final Logger LOG = LoggerFactory.getLogger("CovensHexPatcher/ScriptorGuard");

    private static final int MAX_PACKETS_PER_SECOND = 200;
    private static final int MAX_CHALK_WORD = 64;
    private static final double MAX_TRACE_RANGE = 24.0;
    private static final int MAX_BOOK_CHUNK = 4096;
    private static final int MAX_PAGE_LENGTH = 1024;
    private static final int MAX_PAGES = 100;
    private static final int MAX_TITLE_LENGTH = 32;
    private static final int MAX_DICTIONARY_KEY = 256;
    private static final int MAX_DICTIONARY_VALUE = 4096;
    private static final int MAX_DICTIONARY_CHARS = 200_000;

    private static final int MAX_SPELL_COPIES = 64;
    private static final int MAX_SPELL_WORDS = 1024;

    private static final Map<ServerPlayer, long[]> RATE = new WeakHashMap<>();

    private ScriptorGuard() {
    }

    @SuppressWarnings("unchecked")
    public static <T> NetworkManager.C2SReceiver<T> wrap(ResourceLocation id, NetworkManager.C2SReceiver<T> original) {
        if (!"scriptor".equals(id.getNamespace())) return original;
        String path = id.getPath();
        NetworkManager.C2SReceiver<Object> next = (NetworkManager.C2SReceiver<Object>) original;
        return (payload, player) -> {
            if (!withinRate(player)) return;
            try {
                route(path, payload, player, next);
            } catch (RuntimeException e) {
                LOG.warn("Scriptor packet denied:{} от {}: {}", path, player.getScoreboardName(), e.toString());
            }
        };
    }

    private static boolean withinRate(ServerPlayer player) {
        long second = player.server.getTickCount() / 20;
        long[] state = RATE.computeIfAbsent(player, p -> new long[2]);
        if (state[0] != second) {
            state[0] = second;
            state[1] = 0;
        }
        return ++state[1] <= MAX_PACKETS_PER_SECOND;
    }

    private static void route(String path, Object payload, ServerPlayer player, NetworkManager.C2SReceiver<Object> next) {
        switch (path) {
            case "server_receive_chalk_message" -> {
                if (allowChalk((ScriptorNetworkC2S.SendChalk) payload, player)) next.receive(payload, player);
            }
            case "server_cursor_use_scrollc", "server_cursor_use_bookc" -> {
                if (player.isCreative()) next.receive(payload, player);
            }
            case "server_cursor_use_scroll" -> {
                if (allowIdentify((ScriptorNetworkC2S.Identify) payload, player)) next.receive(payload, player);
            }
            case "server_scroll_networkc" -> {
                if (((ScriptorNetworkC2S.Scroll) payload).getHand() != null) next.receive(payload, player);
            }
            case "server_cursor_use_book" -> useBook((ScriptorNetworkC2S.UseBook) payload, player, next);
            case "server_return_trace_data" -> next.receive(checkTrace((TraceNetwork.Payload) payload, player), player);
            case "write_dictionary" -> {
                if (allowDictionaryWrite((WritingTableNetwork.DictionaryMessage) payload, player))
                    next.receive(payload, player);
            }
            case "delete_dictionary" -> {
                if (((WritingTableNetwork.DictionaryDeleteMessage) payload).getKey() != null)
                    next.receive(payload, player);
            }
            case "write_book" -> writeBook((WritingTableNetwork.BookMessage) payload, player, next);
            case "sign_book" -> signBook((WritingTableNetwork.SignBookMessage) payload, player, next);
            default -> {
                LOG.warn("Unidentified Scriptor packet:{} denied (only tested for 2.0.14-1.21.1)", path);
            }
        }
    }

    private static boolean reachable(ServerPlayer player, BlockPos pos, double range) {
        ServerLevel level = player.serverLevel();
        return level.isInWorldBounds(pos)
            && level.hasChunkAt(pos)
            && player.getEyePosition().distanceToSqr(pos.getCenter()) <= range * range;
    }

    private static boolean allowChalk(ScriptorNetworkC2S.SendChalk message, ServerPlayer player) {
        BlockHitResult hit = message.getHitResult();
        if (hit == null || hit.getBlockPos() == null || hit.getDirection() == null) return false;

        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(held.getItem() instanceof Chalk)) held = player.getItemInHand(InteractionHand.OFF_HAND);
        if (!(held.getItem() instanceof Chalk)) return false;
        if (message.getPermanent() && !(held.getItem() instanceof EngravingTool)) return false;
        if (held.getHoverName().getString().length() > MAX_CHALK_WORD) return false;

        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        return reachable(player, pos, player.blockInteractionRange() + 2.0)
            && player.serverLevel().mayInteract(player, pos);
    }

    private static boolean validSlot(AbstractContainerMenu menu, int slot) {
        return slot >= 0 && slot < menu.slots.size();
    }

    private static boolean allowIdentify(ScriptorNetworkC2S.Identify message, ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!validSlot(menu, message.getSlot())) return false;
        ItemStack carried = menu.getCarried();
        return carried.getItem() instanceof IdentifyScroll
            && !player.getCooldowns().isOnCooldown(carried.getItem())
            && menu.getSlot(message.getSlot()).getItem().getItem() instanceof Spellbook;
    }

    private static void useBook(ScriptorNetworkC2S.UseBook message, ServerPlayer player, NetworkManager.C2SReceiver<Object> next) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!validSlot(menu, message.getSlot())) return;
        Slot slot = menu.getSlot(message.getSlot());
        if (!slot.hasItem() || !slot.allowModification(player)) return;

        ItemStack carried = menu.getCarried();
        boolean scroll = carried.getItem() instanceof SpellScroll;
        boolean inventoryBook = carried.getItem() instanceof Spellbook
            && Boolean.TRUE.equals(carried.get(ScriptorDataComponents.INSTANCE.getINVENTORY_CAST()));
        if (!scroll && !inventoryBook) return;
        if (player.getCooldowns().isOnCooldown(carried.getItem())) return;

        boolean consume = scroll && !player.hasInfiniteMaterials() && willCast(carried, player);
        next.receive(message, player);
        if (consume) carried.shrink(1);
        slot.setChanged();
    }

    private static boolean willCast(ItemStack item, ServerPlayer player) {
        WrittenBookContent content = item.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content == null) return false;
        Spell spell = DictionarySavedData.Companion.computeIfAbsent(player.serverLevel())
            .parse(LimitedBookSerializer.INSTANCE.decodeText(content));
        return spell != null
            && !(spell.getSubject() instanceof HitSubject)
            && EntityCastCooldownExtension.INSTANCE.getCastCooldown(player) <= 0;
    }

    private static TraceNetwork.Payload checkTrace(TraceNetwork.Payload trace, ServerPlayer player) {
        if (trace.getUuid() == null) throw new IllegalArgumentException("trace without uuid");
        TraceNetwork.Payload miss = new TraceNetwork.Payload(trace.getUuid(), TraceNetwork.TYPE.MISS, null, 0, null);
        if (trace.getTraceType() == null) return miss;
        return switch (trace.getTraceType()) {
            case BLOCK -> {
                BlockHitResult hit = trace.getBlockHitResult();
                if (hit == null || hit.getBlockPos() == null || hit.getDirection() == null) yield miss;
                yield reachable(player, hit.getBlockPos(), MAX_TRACE_RANGE) ? trace : miss;
            }
            case ENTITY -> {
                Entity entity = player.serverLevel().getEntity(trace.getEntityId());
                if (entity == null) yield miss;
                Vec3 eye = player.getEyePosition();
                yield entity.getBoundingBox().distanceToSqr(eye) <= MAX_TRACE_RANGE * MAX_TRACE_RANGE ? trace : miss;
            }
            case MISS -> trace;
        };
    }

    private static boolean allowDictionaryWrite(WritingTableNetwork.DictionaryMessage message, ServerPlayer player) {
        String key = message.getKey();
        String value = message.getValue();
        if (key == null || value == null) return false;
        if (key.length() > MAX_DICTIONARY_KEY || value.length() > MAX_DICTIONARY_VALUE) return false;
        if (!(player.containerMenu instanceof WritingTableMenu menu)) return false;

        DictionaryData data = menu.getDictionary().get(ScriptorDataComponents.INSTANCE.getDICTIONARY_DATA());
        long total = key.length() + value.length();
        if (data != null) for (List<String> entry : data.values()) for (String part : entry) total += part.length();
        return total <= MAX_DICTIONARY_CHARS;
    }

    private static void writeBook(WritingTableNetwork.BookMessage message, ServerPlayer player, NetworkManager.C2SReceiver<Object> next) {
        String text = message.getText();
        BlockPos pos = message.getPos();
        if (text == null || pos == null || !message.getContainer() || text.length() > MAX_BOOK_CHUNK) return;
        if (!(player.containerMenu instanceof WritingTableMenu menu) || !menu.stillValid(player) || !pos.equals(menu.getPos())) return;

        ItemStack book = menu.getBook();
        if (!book.is(ScriptorTags.INSTANCE.getWRITABLE_SPELLBOOKS())) return;

        int pages = LimitedBookSerializer.INSTANCE.encodeTextWritable(text).stream()
            .mapToInt(page -> {
                if (page.raw().length() > MAX_PAGE_LENGTH) throw new IllegalArgumentException("page too long");
                return 1;
            }).sum();
        WritableBookContent existing = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (message.getAppend() && existing != null) pages += existing.pages().size();
        if (pages > MAX_PAGES) return;

        next.receive(message, player);
        if (menu.getTable() != null) menu.getTable().setChanged();
    }

    private static void signBook(WritingTableNetwork.SignBookMessage message, ServerPlayer player, NetworkManager.C2SReceiver<Object> next) {
        if (!(player.containerMenu instanceof WritingTableMenu menu)) return;
        WritableBookContent content = menu.getBook().get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (content == null) return;
        String text = LimitedBookSerializer.INSTANCE.decodeText(content);
        if (LimitedBookSerializer.INSTANCE.encodeText(text).size() > MAX_PAGES) return;

        String title = message.getTitle() == null ? "Spell" : message.getTitle();
        if (title.length() > MAX_TITLE_LENGTH) title = title.substring(0, MAX_TITLE_LENGTH);
        next.receive(new WritingTableNetwork.SignBookMessage(title), player);
    }

    public static boolean spellTooComplex(String text, DictionarySavedData dictionary) {
        if (text == null) return false;
        long copies = 1;
        long words = 0;
        for (String token : text.split("\\s+")) {
            if (token.isEmpty()) continue;
            String key = dictionary.parseWord(token);
            if (key != null && key.startsWith("other:copy_x")) {
                try {
                    copies *= Integer.parseInt(key.substring("other:copy_x".length()));
                } catch (NumberFormatException e) {
                    return true;
                }
                if (copies > MAX_SPELL_COPIES) return true;
                continue;
            }
            words += copies;
            copies = 1;
            if (words > MAX_SPELL_WORDS) return true;
        }
        return false;
    }
}
