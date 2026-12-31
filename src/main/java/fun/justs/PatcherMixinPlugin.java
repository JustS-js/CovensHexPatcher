package fun.justs;

import fun.justs.naturalistperf.NaturalistSelector;
import fun.justs.lunatrick.KeyboardGestureSelector;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.selectors.TargetSelector;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PatcherMixinPlugin implements IMixinConfigPlugin {
    private static final FabricLoader LOADER = FabricLoader.getInstance();
    private static final Map<String, String> MOD_BY_GROUP = Map.ofEntries(
        Map.entry("accessories", "accessories"),
        Map.entry("animalgarden", "animalgarden_commonraven"),
        Map.entry("artistry", "artistry"),
        Map.entry("brewin", "brewinandchewin"),
        Map.entry("elixirum", "elixirum"),
        Map.entry("enchanted", "enchanted"),
        Map.entry("enchantingoverhauled", "enchanting_overhauled"),
        Map.entry("eternalnether", "eternalnether"),
        Map.entry("furniture", "furniture"),
        Map.entry("galosphere", "galosphere"),
        Map.entry("gateways", "immersive_gateways"),
        Map.entry("golemoverhaul", "golemoverhaul"),
        Map.entry("heracles", "heracles"),
        Map.entry("historystages", "historystages"),
        Map.entry("illagerinvasion", "illagerinvasion"),
        Map.entry("lootr", "lootr"),
        Map.entry("lunatrick", "lunatrick"),
        Map.entry("losttrinkets", "losttrinkets"),
        Map.entry("mathtricks", "trickster-math-tricks"),
        Map.entry("naturalist", "naturalist"),
        Map.entry("ndu", "netherdepthsupgrade"),
        Map.entry("partytrick", "partytrick"),
        Map.entry("potionsauce", "potionsauce"),
        Map.entry("scriptor", "scriptor"),
        Map.entry("surveyor", "surveyor"),
        Map.entry("trickster", "trickster"),
        Map.entry("unfocused", "unfocused"),
        Map.entry("vanillabackport", "vanillabackport"),
        Map.entry("yagm", "yagm")
    );
    private static final Map<String, List<String>> EXTRA_MODS = Map.ofEntries(
        Map.entry("enchanted.AltarBlockMixin", List.of("stateobserver")),
        Map.entry("elixirum.BrewingStandHooksMixin", List.of("potionsauce")),
        Map.entry("elixirum.ItemStackHooksMixin", List.of("accessories")),
        Map.entry("potionsauce.BrewingStandBlockEntityMixin", List.of("elixirum")),
        Map.entry("ndu.LavaFishingBobberMixin", List.of("trickster")),
        Map.entry("ndu.LavaFishingTrebleHooksMixin", List.of("losttrinkets")),
        Map.entry("ndu.LavaFishingRodItemMixin", List.of("trickster")),
        Map.entry("scriptor.MinecraftServerExtensionMixin", List.of("unfocused")),
        Map.entry("scriptor.NetworkManagerMixin", List.of("unfocused")),
        Map.entry("trickster.MladyPacketMixin", List.of("accessories")),
        Map.entry("sophisticated.HopperUpgradeWrapperMixin", List.of("sophisticatedstorage")),
        Map.entry("sophisticated.SettingsContainerMenuMixin", List.of("sophisticatedbackpacks", "sophisticatedstorage")),
        Map.entry("sophisticated.BackpackSettingsContainerMenuAccessor", List.of("sophisticatedbackpacks")),
        Map.entry("sophisticated.BlockToolSwapPayloadMixin", List.of("sophisticatedbackpacks")),
        Map.entry("sophisticated.InventoryInteractionPayloadMixin", List.of("sophisticatedbackpacks")),
        Map.entry("sophisticated.RequestBackpackInventoryContentsPayloadMixin", List.of("sophisticatedbackpacks")),
        Map.entry("sophisticated.OpenStorageInventoryPayloadMixin", List.of("sophisticatedstorage")),
        Map.entry("sophisticated.RequestStorageContentsPayloadMixin", List.of("sophisticatedstorage"))
    );

    private static boolean useBalance() {
        return LOADER.getModContainer("scriptor")
            .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("2.0.14-1.21.1"))
            .orElse(false);
    }

    @Override
    public void onLoad(String mixinPackage) {
        if (mixinPackage.equals("fun.justs.mixin") && LOADER.isModLoaded("naturalist")) {
            TargetSelector.register(NaturalistSelector.class, "naturalistperf");
        }
        if (mixinPackage.equals("fun.justs.client.mixin") && LOADER.isModLoaded("lunatrick")) {
            TargetSelector.register(KeyboardGestureSelector.class, "lunatrick");
        }
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        String relative = mixin.substring(mixin.lastIndexOf(".mixin.") + ".mixin.".length());
        String group = relative.substring(0, relative.indexOf('.'));
        boolean loaded = switch (group) {
            case "minecraft" -> true;
            case "sophisticated" -> LOADER.isModLoaded("sophisticatedcore");
            case "partytrick", "mathtricks" ->
                LOADER.isModLoaded(MOD_BY_GROUP.get(group)) && LOADER.isModLoaded("trickster");
            case "scriptorborder" -> LOADER.isModLoaded("scriptor");
            case "scriptorbalance" -> useBalance();
            case "scriptorledger" -> LOADER.isModLoaded("scriptor") && LOADER.isModLoaded("ledger");
            case "yagmpos" -> LOADER.isModLoaded("yagm");
            case "naturalistperf" -> LOADER.isModLoaded("naturalist");
            default -> MOD_BY_GROUP.containsKey(group) && LOADER.isModLoaded(MOD_BY_GROUP.get(group));
        };
        return loaded && EXTRA_MODS.getOrDefault(relative, List.of()).stream().allMatch(LOADER::isModLoaded);
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
