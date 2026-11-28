package dev.sefiraat.cultivation.implementation.slimefun.tools;


import io.github.thebusybiscuit.slimefun5.implementation.Slimefun;
import com.google.common.base.Preconditions;
import dev.sefiraat.cultivation.Registry;
import dev.sefiraat.cultivation.api.slimefun.groups.CultivationGroups;
import dev.sefiraat.cultivation.api.slimefun.plant.BreedingPair;
import dev.sefiraat.cultivation.api.utils.StatisticUtils;
import dev.sefiraat.cultivation.implementation.slimefun.CultivationStacks;
import dev.sefiraat.cultivation.implementation.utils.Keys;
import dev.sefiraat.cultivation.libs.sefilib.string.Theme;
import io.github.thebusybiscuit.slimefun5.libraries.dough.data.persistent.PersistentDataAPI;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.core.handlers.ItemUseHandler;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.ThreadLocalRandom;
import dev.sefiraat.cultivation.implementation.localization.Messages;

public class RecipeUnlock extends SlimefunItem {
    public RecipeUnlock() {
        super(CultivationGroups.HIDDEN_CONTENT, CultivationStacks.RECIPE_UNLOCK, RecipeType.NULL, new ItemStack[0]);
    }

    @Override
    public void preRegister() {
        addItemHandler(getItemHandler());
    }

    /**
     * @implNote The script is taken by clearing the hand: on 1.9 and 1.10 a live stack set to amount 0 stays held,
     *           so one script could be read forever (see core's {@code InventoryCompat#consumeSlot}).
     */
    @Nonnull
    public ItemUseHandler getItemHandler() {
        return playerRightClickEvent -> {
            Player player = playerRightClickEvent.getPlayer();
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            String possibleId = getRecipeUnlockId(itemStack);
            if (possibleId == null) {
                return;
            }
            SlimefunItem slimefunItem = SlimefunItem.getById(possibleId);
            if (slimefunItem == null) {
                return;
            }
            StatisticUtils.unlockDiscovery(player, possibleId);
            String message = Messages.get(player, "knowledge-script.learned", "You have learned how to breed %plant%.")
                .replace("%plant%", Slimefun.getItemTranslationService().getName(player, slimefunItem) + Theme.SUCCESS);
            player.getInventory().setItemInMainHand(null);
            player.sendMessage(Theme.SUCCESS.apply(message));
        };
    }

    public ItemStack generateRandomRecipeUnlock() {
        int randomUpper = Registry.getInstance().getPlantBreedingPairs().size();
        int random = ThreadLocalRandom.current().nextInt(randomUpper);
        BreedingPair pair = Registry.getInstance().getPlantBreedingPairs().get(random);
        String childId = pair.getChild().getId();
        ItemStack itemStack = getItem().clone();
        ItemMeta itemMeta = itemStack.getItemMeta();

        Preconditions.checkArgument(itemMeta != null, "Shouldn't be possible, but ItemMeta is null.");

        setPersistence(itemMeta, childId);

        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private void setPersistence(@Nonnull ItemMeta itemMeta, @Nonnull String id) {
        PersistentDataAPI.set(itemMeta, Keys.RECIPE_ID, PersistentDataType.STRING, id);
    }

    @Nullable
    private String getRecipeUnlockId(@Nonnull ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();

        Preconditions.checkArgument(itemMeta != null, "Shouldn't be possible, but ItemMeta is null.");
        return PersistentDataAPI.getString(itemMeta, Keys.RECIPE_ID);
    }
}
