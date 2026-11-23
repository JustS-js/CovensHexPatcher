package fun.justs.heracles;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Map;

public final class HeraclesText {
    private static final String PREFIX = "covenshexpatcher.heracles.";
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("Groups", "groups"),
            Map.entry("New Quest", "new_quest"),
            Map.entry("⚙ Settings", "settings_menu"),
            Map.entry("Reset Progress", "reset_progress"),
            Map.entry("Delete", "delete"),
            Map.entry("Create", "create"),
            Map.entry("Group Settings", "group_settings"),
            Map.entry("Group Name:", "group_name_label"),
            Map.entry("Group Name", "group_name"),
            Map.entry("Icon:", "icon_label"),
            Map.entry("Background URL:", "background_url_label"),
            Map.entry("Background URL/Path", "background_path"),
            Map.entry("Background Opacity %:", "background_opacity_label"),
            Map.entry("Background Opacity %", "background_opacity"),
            Map.entry("Delete Group", "delete_group"),
            Map.entry("Save", "save"),
            Map.entry("Edit Selectable Rewards", "edit_selectable_rewards"),
            Map.entry("Add Reward", "add_reward"),
            Map.entry("Add Task", "add_task"),
            Map.entry("Are you sure you want to delete this quest?", "confirm_delete_quest"),
            Map.entry("Reward Display", "reward_display"),
            Map.entry("Task Display", "task_display"),
            Map.entry("Display Link", "display_link"),
            Map.entry("Label", "link_label"),
            Map.entry("Link", "link_url"),
            Map.entry("Edit", "edit"),
            Map.entry("Are you sure you want to delete this?", "confirm_delete"),
            Map.entry("Copy ID", "copy_id"),
            Map.entry("Dependents", "dependents"),
            Map.entry("Show all items", "show_all_items"),
            Map.entry("Show inventory", "show_inventory"),
            Map.entry("Search...", "search_placeholder"),
            Map.entry("Quest not found", "quest_not_found"),
            Map.entry("Invalid JSON file.", "invalid_json"),
            Map.entry("Invalid file type, must be a .json file.", "invalid_quest_file_type"),
            Map.entry("An error occurred while rendering this element", "render_error"),
            Map.entry("Details", "details"),
            Map.entry("Only https is supported for iframes", "iframe_https"),
            Map.entry("Host is not allowed", "iframe_host"),
            Map.entry("You must be holding a Quest Barrier to use this command.", "barrier_required"),
            Map.entry("Quests:", "barrier_quests"),
            Map.entry("Until UI refactor you can only use /heracles barrier [add|remove] [quest]", "barrier_manage_quests")
    );

    private HeraclesText() {}

    public static MutableComponent label(String literal) {
        if (literal == null) return null;
        String key = LABELS.get(literal);
        return key == null ? null : text(key, literal.replace("%", "%%"));
    }

    public static MutableComponent text(String key, String fallback, Object... arguments) {
        return Component.translatableWithFallback(PREFIX + key, fallback, arguments);
    }

    public static String resolveLabel(String literal) {
        MutableComponent label = label(literal);
        return label == null ? literal : label.getString();
    }
}
