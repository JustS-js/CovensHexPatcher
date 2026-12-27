package fun.justs;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Dependencies of resources in the built-in overrides pack, including cross-mod recipes and loot. */
public final class PatchDataDependencies {
    private static final Set<String> MOD_NAMESPACES = Set.of(
        "betteroceanmonuments", "betterdungeons", "bettermineshafts", "betterwitchhuts", "cinderscapes",
        "elixirum", "enchanted", "eternalnether", "farmersdelight", "galosphere", "illagerinvasion",
        "losttrinkets", "lost-trinkets-accessory-compat", "naturalist", "natures_delight", "natures_spirit", "netherdepthsupgrade",
        "partytrick", "ribbits", "scriptor", "sophisticatedbackpacks", "sophisticatedstorage", "stellarity",
        "trickster", "vanillabackport", "yungscavebiomes"
    );
    private static final Map<String, String> MOD_ALIASES = Map.of("enchantencore", "mr_enchantments_encore");
    private static final Pattern IDENTIFIER =
        Pattern.compile("(?<![a-z0-9_./-])([a-z][a-z0-9_.-]*):[a-z0-9_./-]+");
    private static final String INJECT = "loot_table/inject/";

    private PatchDataDependencies() {}

    private static boolean loaded(String namespace) {
        String mod = MOD_ALIASES.get(namespace);
        if (mod == null && MOD_NAMESPACES.contains(namespace)) mod = namespace;
        return mod == null || FabricLoader.getInstance().isModLoaded(mod);
    }

    public static boolean allows(ResourceLocation resource, String contents) {
        if (!loaded(resource.getNamespace())) return false;

        String path = resource.getPath();
        if (resource.getNamespace().equals("minecraft")) {
            if (path.equals("loot_table/blocks/blackstone.json") && !loaded("stellarity")) return false;
            if (path.equals("tags/block/transport_item_destination_blocks.json") && !loaded("vanillabackport")) return false;
        }
        String owner = null;
        if (path.startsWith(INJECT)) {
            String target = path.substring(INJECT.length());
            int slash = target.indexOf('/');
            if (slash < 0) return false;
            owner = target.substring(0, slash);
            if (!loaded("losttrinkets")) return false;
        } else if (path.startsWith("conversion/")) {
            owner = "trickster";
        } else if (path.startsWith("recipe/enchanted/")) {
            owner = "enchanted";
        } else if (path.startsWith("function/stellarity/")) {
            if (!loaded("trickster") || !loaded("enchanted")) return false;
            owner = "stellarity";
        } else {
            int slash = path.indexOf('/');
            if (slash >= 0) owner = path.substring(0, slash);
        }
        if (owner != null && !loaded(owner)) return false;
        return IDENTIFIER.matcher(contents).results().allMatch(id -> loaded(id.group(1)));
    }
}
