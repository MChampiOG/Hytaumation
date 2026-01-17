package org.example.docs.gettingstarted;

// Example from: hytale-docs/content/getting-started/creating-a-plugin.en.md
// This file tests that ALL code examples from the page compile correctly

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.util.logging.Level;

/**
 * Tests creating-a-plugin.en.md documentation
 *
 * From "Main Plugin Class" section (lines 85-118)
 */
public class CreatingPluginExample extends JavaPlugin {

    public CreatingPluginExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // Called during plugin initialization
        // Register configs, prepare resources
        getLogger().at(Level.INFO).log("MyPlugin is setting up!");
    }

    @Override
    public void start() {
        // Called when the plugin starts
        // Register commands, events, entities
        getLogger().at(Level.INFO).log("MyPlugin has started!");
    }

    @Override
    public void shutdown() {
        // Called when the plugin is stopping
        // Clean up resources
        getLogger().at(Level.INFO).log("MyPlugin is shutting down!");
    }

    // ============================================
    // From "Logger API" section (lines 129-138)
    // ============================================
    public void testLoggerAPI() {
        String playerName = "TestPlayer";

        // Basic logging
        getLogger().at(Level.INFO).log("Information message");
        getLogger().at(Level.WARNING).log("Warning message");
        getLogger().at(Level.SEVERE).log("Error message");

        // With formatting
        getLogger().at(Level.INFO).log("Player %s joined the game", playerName);
    }
}
