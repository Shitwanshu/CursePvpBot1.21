package com.cursepvp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GUIManager implements Listener {
    
    private final CursePvpBot plugin;
    private final Map<UUID, Inventory> openGUIs;
    
    public GUIManager(CursePvpBot plugin) {
        this.plugin = plugin;
        this.openGUIs = new HashMap<>();
    }
    
    public void openBotGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, "§6§lMystic Steal GUI Store");
        
        // Add armor pieces (same positions as in the image)
        // Row 2: Helmet, Chestplate, Leggings, Boots
        gui.setItem(10, createArmorItem(Material.NETHERITE_HELMET, "§5Netherite Helmet"));
        gui.setItem(11, createArmorItem(Material.NETHERITE_CHESTPLATE, "§5Netherite Chestplate"));
        gui.setItem(12, createArmorItem(Material.NETHERITE_LEGGINGS, "§5Netherite Leggings"));
        gui.setItem(13, createArmorItem(Material.NETHERITE_BOOTS, "§5Netherite Boots"));
        
        // Row 3: Red items (enchanted books for different protections)
        gui.setItem(19, createEnchantedBook(Enchantment.PROTECTION_EXPLOSIONS, 4, "§cBlast Protection IV"));
        gui.setItem(20, createEnchantedBook(Enchantment.PROTECTION_EXPLOSIONS, 4, "§cBlast Protection IV"));
        gui.setItem(21, createEnchantedBook(Enchantment.OXYGEN, 3, "§aRespiration III"));
        gui.setItem(22, createEnchantedBook(Enchantment.PROTECTION_EXPLOSIONS, 4, "§cBlast Protection IV"));
        
        // Add Protection IV book on the right side
        gui.setItem(24, createEnchantedBook(Enchantment.PROTECTION_ENVIRONMENTAL, 4, "§9Protection IV"));
        
        // Add Unbreaking book
        gui.setItem(32, createEnchantedBook(Enchantment.DURABILITY, 3, "§6Unbreaking III"));
        
        // Add other enchanted books
        gui.setItem(33, createEnchantedBook(Enchantment.MENDING, 1, "§eMending"));
        
        // Fill empty slots with glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
        
        player.openInventory(gui);
        openGUIs.put(player.getUniqueId(), gui);
    }
    
    private ItemStack createArmorItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
            "§7Click to enchant this armor piece",
            "§7with the enchantment books around it"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    private ItemStack createEnchantedBook(Enchantment enchantment, int level, String name) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.addStoredEnchant(enchantment, level, true);
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
            "§7Click on armor to apply this enchantment",
            "§7Level: " + level
        ));
        book.setItemMeta(meta);
        return book;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        
        if (!openGUIs.containsKey(player.getUniqueId())) return;
        
        event.setCancelled(true);
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        
        // Handle armor enchantment
        if (isArmorPiece(clickedItem.getType())) {
            handleArmorEnchantment(player, clickedItem);
        } else if (clickedItem.getType() == Material.ENCHANTED_BOOK) {
            player.sendMessage("§eClick on an armor piece to apply this enchantment!");
        }
        
        // Check distance from bot and close GUI if too far
        if (plugin.getBotManager().shouldCloseGUI(player)) {
            closeGUI(player);
            player.sendMessage("§cYou moved too far from the bot! GUI closed.");
        }
    }
    
    private boolean isArmorPiece(Material material) {
        return material == Material.NETHERITE_HELMET ||
               material == Material.NETHERITE_CHESTPLATE ||
               material == Material.NETHERITE_LEGGINGS ||
               material == Material.NETHERITE_BOOTS;
    }
    
    private void handleArmorEnchantment(Player player, ItemStack armorPiece) {
        // Create enchanted armor piece
        ItemStack enchantedArmor = armorPiece.clone();
        
        // Add enchantments based on armor type
        switch (armorPiece.getType()) {
            case NETHERITE_HELMET:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                addSafeEnchantment(enchantedArmor, "RESPIRATION", 3);
                break;
            case NETHERITE_CHESTPLATE:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                break;
            case NETHERITE_LEGGINGS:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                break;
            case NETHERITE_BOOTS:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                addSafeEnchantment(enchantedArmor, "FEATHER_FALLING", 4);
                break;
        }
        
        // Give the enchanted armor to the player
        if (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(enchantedArmor);
            player.sendMessage("§aYou received enchanted " + armorPiece.getType().name().toLowerCase() + "!");
        } else {
            player.getWorld().dropItemNaturally(player.getLocation(), enchantedArmor);
            player.sendMessage("§eYour inventory is full! Enchanted armor dropped on the ground.");
        }
    }
    
    public void closeGUI(Player player) {
        if (openGUIs.containsKey(player.getUniqueId())) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
        }
    }
    
    public boolean hasOpenGUI(Player player) {
        return openGUIs.containsKey(player.getUniqueId());
    }
    
    // Helper method for safe enchantment handling across versions
    private void addSafeEnchantment(ItemStack item, String enchantmentName, int level) {
        Enchantment enchantment = null;
        
        // Try new naming first (1.21+), then fall back to legacy names
        switch (enchantmentName.toUpperCase()) {
            case "PROTECTION":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("protection"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_ENVIRONMENTAL;
                break;
            case "UNBREAKING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("unbreaking"));
                if (enchantment == null) enchantment = Enchantment.DURABILITY;
                break;
            case "MENDING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("mending"));
                if (enchantment == null) enchantment = Enchantment.MENDING;
                break;
            case "RESPIRATION":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("respiration"));
                if (enchantment == null) enchantment = Enchantment.OXYGEN;
                break;
            case "FEATHER_FALLING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("feather_falling"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_FALL;
                break;
        }
        
        if (enchantment != null) {
            item.addUnsafeEnchantment(enchantment, level);
        }
    }
}
