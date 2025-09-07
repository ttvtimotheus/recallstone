package dev.timo.recallstone;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * RecallStone - A Paper plugin for craftable teleportation items
 * 
 * Provides players with craftable Recall Stones that can be bound to locations
 * and used for teleportation with warmup, cooldown, and safety features.
 * 
 * @author Timo
 * @version 1.0.0
 */
public class RecallStonePlugin extends JavaPlugin {
    
    private static RecallStonePlugin instance;
    private MiniMessage miniMessage;
    private RecallListener recallListener;
    
    /**
     * Gets the plugin instance
     * @return The plugin instance
     */
    public static RecallStonePlugin getInstance() {
        return instance;
    }
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Initialize MiniMessage
        miniMessage = MiniMessage.miniMessage();
        
        // Save default config
        saveDefaultConfig();
        
        // Register recipes
        RecallItem.addRecipe(this);
        
        // Register events
        recallListener = new RecallListener(this);
        getServer().getPluginManager().registerEvents(recallListener, this);
        
        // Register commands
        getCommand("recall").setExecutor(new RecallCommand(this));
        
        // Log plugin enabled
        getLogger().info("RecallStone enabled");
    }
    
    @Override
    public void onDisable() {
        // Cancel any active warmups
        if (recallListener != null) {
            recallListener.cancelAllWarmups();
        }
        
        getLogger().info("RecallStone disabled");
    }
    
    /**
     * Gets the MiniMessage instance for parsing text components
     * @return The MiniMessage instance
     */
    public MiniMessage getMiniMessage() {
        return miniMessage;
    }
    
    /**
     * Parses a MiniMessage string into a Component
     * @param message The message string to parse
     * @return The parsed Component
     */
    public Component parseMessage(String message) {
        return miniMessage.deserialize(message);
    }
}
