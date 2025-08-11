package com.cursepvp;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.Location;

public class CursePvpBot extends JavaPlugin {
    
    private BotManager botManager;
    private GUIManager guiManager;
    
    @Override
    public void onEnable() {
        getLogger().info("CursePvpBot plugin has been enabled!");
        
        // Initialize managers
        this.botManager = new BotManager(this);
        this.guiManager = new GUIManager(this);
        
        // Register events
        getServer().getPluginManager().registerEvents(guiManager, this);
        getServer().getPluginManager().registerEvents(botManager, this);
        
        // Save default config if it doesn't exist
        saveDefaultConfig();
    }
    
    @Override
    public void onDisable() {
        getLogger().info("CursePvpBot plugin has been disabled!");
        
        // Clean up any active bots
        if (botManager != null) {
            botManager.removeAllBots();
        }
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        switch (command.getName().toLowerCase()) {
            case "bot":
                guiManager.openBotGUI(player);
                return true;
                
            case "summonbot":
                if (args.length == 0) {
                    // Summon bot at player's location
                    botManager.summonBot(player.getLocation(), player);
                    player.sendMessage("§aCursePvpBot has been summoned!");
                } else if (args[0].equalsIgnoreCase("amethyst")) {
                    // Check if player has amethyst shard
                    if (player.getInventory().contains(Material.AMETHYST_SHARD)) {
                        player.getInventory().removeItem(new org.bukkit.inventory.ItemStack(Material.AMETHYST_SHARD, 1));
                        botManager.summonBot(player.getLocation(), player);
                        player.sendMessage("§aCursePvpBot has been summoned using amethyst!");
                    } else {
                        player.sendMessage("§cYou need an amethyst shard to summon the bot!");
                    }
                }
                return true;
                
            default:
                return false;
        }
    }
    
    public BotManager getBotManager() {
        return botManager;
    }
    
    public GUIManager getGUIManager() {
        return guiManager;
    }
}
