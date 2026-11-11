package fun.justs.elixirum;

import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Ars Elixirum 0.2.2 builds part of its UI with Component.literal("English text").
 * These strings are mapped to translation keys; the English text stays as the fallback,
 * so nothing changes when no translation is loaded.
 */
public final class ElixirumText {
    public static final String PREFIX = "covenshexpatcher.elixirum.";
    private static final String EXTRACT_OF = "Extract of ";

    private static final Map<String, String> KEYS = Map.ofEntries(
            // common
            Map.entry("Water", "water"),
            Map.entry("Regenerating...", "command.regenerating"),
            // cauldron / details panel
            Map.entry("Recipe", "recipe"),
            Map.entry("Discovered Essences", "discovered_essences"),
            Map.entry("Nothing selected", "nothing_selected"),
            Map.entry("Cap", "cap"),
            Map.entry("Shape", "shape"),
            Map.entry("Details", "details"),
            // recent elixirs
            Map.entry("Save", "save"),
            Map.entry("Saved", "saved"),
            Map.entry("Recent Elixirs", "recent_elixirs"),
            Map.entry("You haven't brewed any elixirs", "recent_elixirs.empty"),
            // collection
            Map.entry("Remove", "remove"),
            Map.entry("Confirm", "confirm"),
            Map.entry("Collection", "collection"),
            Map.entry("Collection is empty", "collection.empty"),
            // compendium
            Map.entry("ⓘ Note", "note"),
            Map.entry("Compendium", "compendium"),
            Map.entry("Getting Started", "compendium.getting_started"),
            Map.entry("Essences", "compendium.essences"),
            Map.entry("Extras", "compendium.extras"),
            Map.entry("Ars Elixirum was created in just three weeks for the CurseForge modjam. As it is a very complex mod, some planned content had to be postponed due to the deadline. However, the mod will be receiving frequent and substantial content updates soon, and your participation, feedback, and ideas can help shape the future of Ars Elixirum! Join our Discord server (button at the end of the page) to share your thoughts and stay updated on the latest developments.", "compendium.contribution.intro"),
            Map.entry("Here are some features we are prioritizing for upcoming updates:", "compendium.contribution.list"),
            Map.entry("Catastrophes and Reactions: The contents of your cauldron won't always be stable during brewing. Expect dangerous reactions that will force you to carefully plan your alchemical lab to create truly powerful elixirs!", "compendium.contribution.reactions"),
            Map.entry("Ancient Recipes: Unearth ancient elixir recipes as treasures, offering unique effects that cannot be achieved through other means.", "compendium.contribution.ancient_recipes"),
            Map.entry("Global Spells: Find fragments of ancient scrolls to brew spells that temporarily alter the entire world! ", "compendium.contribution.global_spells"),
            Map.entry("Personalized Recipe Books: Combine recipes from your collection into recipe book items that can be shared with other players.", "compendium.contribution.recipe_books"),
            Map.entry("More Elixir Effects for Every Situation: Expand your potion repertoire with a wider variety of effects.", "compendium.contribution.more_effects"),
            Map.entry("Versatile Elixir Applications: Explore new ways to utilize elixirs, tailored to different situations and environments.", "compendium.contribution.applications"),
            Map.entry("We look forward to your feedback and contributions as we continue to develop Ars Elixirum.", "compendium.contribution.outro")
    );

    private ElixirumText() {}

    /** Translatable replacement for a hardcoded literal, or null if the text is not one of ours. */
    public static MutableComponent translate(String text) {
        if (text == null) return null;
        String key = KEYS.get(text);
        if (key != null) return Component.translatableWithFallback(PREFIX + key, text);
        if (text.startsWith(EXTRACT_OF)) {
            String essence = text.substring(EXTRACT_OF.length());
            return Component.translatableWithFallback(PREFIX + "extract_of", EXTRACT_OF + "%s", essence);
        }
        return null;
    }

    public static Map<String, String> keys() { return KEYS; }
}
