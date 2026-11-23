package fun.justs.client.mixin.heracles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.heracles.HeraclesText;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
        "earth.terrarium.heracles.client.ui.quests.AbstractQuestsScreen",
        "earth.terrarium.heracles.client.ui.quests.QuestDetailsInitializer",
        "earth.terrarium.heracles.client.ui.quests.EditActionHandler",
        "earth.terrarium.heracles.client.ui.modals.DeleteConfirmModal",
        "earth.terrarium.heracles.client.ui.modals.CreateObjectModal",
        "earth.terrarium.heracles.client.ui.modals.GroupSettingsModal",
        "earth.terrarium.heracles.client.ui.modals.CreateQuestModal",
        "earth.terrarium.heracles.client.ui.modals.EditRewardsMapModal",
        "earth.terrarium.heracles.client.ui.modals.CreateGroupModal",
        "earth.terrarium.heracles.client.ui.quest.editng.EditRewardsQuestScreen",
        "earth.terrarium.heracles.client.ui.quest.editng.EditTasksQuestScreen",
        "earth.terrarium.heracles.client.components.quests.QuestWidget",
        "earth.terrarium.heracles.client.components.quest.editor.overlays.ObjectModal",
        "earth.terrarium.heracles.client.components.quest.editor.overlays.LinkModal",
        "earth.terrarium.heracles.client.components.lists.AbstractEditListEntry",
        "earth.terrarium.heracles.client.components.lists.rewards.RewardsList",
        "earth.terrarium.heracles.client.components.widgets.item.ItemScreen",
        "earth.terrarium.heracles.client.widgets.modals.upload.UploadModalItem",
        "earth.terrarium.heracles.api.client.settings.base.RewardsMapSetting"
})
public abstract class HeraclesClientTextMixin {
    @WrapOperation(method = {"*", "<init>", "<clinit>"}, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent covenshexpatcher$translateLabel(String text, Operation<MutableComponent> original) {
        MutableComponent label = HeraclesText.label(text);
        if (label != null) return label;

        String prefix = "Are you sure you want to delete the group \"";
        String suffix = "\"? This cannot be undone!";
        if (text.startsWith(prefix) && text.endsWith(suffix)) {
            return HeraclesText.text("confirm_delete_group", prefix + "%s" + suffix,
                    text.substring(prefix.length(), text.length() - suffix.length()));
        }

        String rewardPrefix = "Edit (";
        String rewardSuffix = " rewards)";
        if (text.startsWith(rewardPrefix) && text.endsWith(rewardSuffix)) {
            String count = text.substring(rewardPrefix.length(), text.length() - rewardSuffix.length());
            if (!count.isEmpty() && count.chars().allMatch(Character::isDigit)) {
                return HeraclesText.text("edit_reward_count", rewardPrefix + "%s" + rewardSuffix, count);
            }
        }

        String missingKeyPrefix = "Missing Key '";
        String missingKeySuffix = "' in object.";
        if (text.startsWith(missingKeyPrefix) && text.endsWith(missingKeySuffix)) {
            return HeraclesText.text("import_missing_key", missingKeyPrefix + "%s" + missingKeySuffix,
                    text.substring(missingKeyPrefix.length(), text.length() - missingKeySuffix.length()));
        }
        return original.call(text);
    }
}
