package wtf.flonxi.battleRoyalePlugin.managers;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KitManager {

    private static final Random random = new Random();
    private final BattleRoyalePlugin plugin;

    public KitManager(BattleRoyalePlugin plugin) {
        this.plugin = plugin;
    }

    public void giveRandomKit(Player player) {
        if (!plugin.getConfig().getBoolean("kits.enabled", true)) {
            return;
        }

        List<String> availableKits = new ArrayList<>();
        if (plugin.getConfig().getBoolean("kits.warrior.enabled", true)) availableKits.add("warrior");
        if (plugin.getConfig().getBoolean("kits.archer.enabled", true)) availableKits.add("archer");
        if (plugin.getConfig().getBoolean("kits.tank.enabled", true)) availableKits.add("tank");
        if (plugin.getConfig().getBoolean("kits.assassin.enabled", true)) availableKits.add("assassin");
        if (plugin.getConfig().getBoolean("kits.support.enabled", true)) availableKits.add("support");

        if (availableKits.isEmpty()) {
            return;
        }

        String kit = availableKits.get(random.nextInt(availableKits.size()));
        giveKit(player, kit);
    }

    public void giveKit(Player player, String kitName) {
        String path = "kits." + kitName + ".items.";
        
        addEnchantedItemFromConfig(player, path + "sword", path + "sword-enchant");
        addEnchantedItemFromConfig(player, path + "bow", path + "bow-enchant");
        
        addItemFromConfig(player, path + "arrows");
        addItemFromConfig(player, path + "helmet");
        addItemFromConfig(player, path + "chestplate");
        addItemFromConfig(player, path + "leggings");
        addItemFromConfig(player, path + "boots");
        addItemFromConfig(player, path + "shield");
        addItemFromConfig(player, path + "golden-apple");
        addItemFromConfig(player, path + "food");
        addItemFromConfig(player, path + "blocks");
    }

    private void addItemFromConfig(Player player, String path) {
        String itemData = plugin.getConfig().getString(path);
        if (itemData == null) return;

        try {
            String[] parts = itemData.split(":");
            Material material = Material.getMaterial(parts[0]);
            if (material == null) return;

            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            player.getInventory().addItem(new ItemStack(material, amount));
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            plugin.getLogger().warning("Invalid item config at " + path + ": " + itemData);
        }
    }

    private void addEnchantedItemFromConfig(Player player, String itemPath, String enchantPath) {
        String enchantData = plugin.getConfig().getString(enchantPath);
        String itemData = plugin.getConfig().getString(itemPath);
        
        if (itemData == null) return;

        try {
            String[] parts = itemData.split(":");
            Material material = Material.getMaterial(parts[0]);
            if (material == null) return;

            ItemStack item = new ItemStack(material);
            
            if (enchantData != null) {
                String[] enchantParts = enchantData.split(":");
                Enchantment enchant = Enchantment.getByName(enchantParts[0]);
                if (enchant != null) {
                    int level = enchantParts.length > 1 ? Integer.parseInt(enchantParts[1]) : 1;
                    item.addUnsafeEnchantment(enchant, level);
                }
            }

            player.getInventory().addItem(item);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            plugin.getLogger().warning("Invalid enchanted item config at " + itemPath + "/" + enchantPath);
        }
    }
}
