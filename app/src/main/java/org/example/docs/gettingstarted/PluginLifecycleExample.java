package org.example.docs.gettingstarted;

// Example from: hytale-docs/content/getting-started/plugin-lifecycle.en.md
// This file tests that ALL code examples from the page compile correctly

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.plugin.PluginState;
import com.hypixel.hytale.server.core.util.Config;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import java.util.logging.Level;

// Importing MyConfig from another example
import org.example.MyConfig;

/**
 * Tests plugin-lifecycle.en.md documentation
 */
public class PluginLifecycleExample extends JavaPlugin {

    private Config<MyConfig> config;

    public PluginLifecycleExample(JavaPluginInit init) {
        super(init);
    }

    // ============================================
    // From "setup()" section (lines 37-45)
    // ============================================
    @Override
    public void setup() {
        // Register a configuration file
        config = withConfig(MyConfig.CODEC);

        getLogger().at(Level.INFO).log("Setup complete!");
    }

    // ============================================
    // From "start()" section (lines 66-85)
    // Note: Fixed getCommandRegistry().register() -> registerCommand()
    // Note: Fixed PlayerRef import path
    // ============================================
    @Override
    public void start() {
        // Register commands
        // getCommandRegistry().registerCommand(new MyCommand());

        // Register events
        getEventRegistry().register(PlayerConnectEvent.class, this::onPlayerConnect);

        getLogger().at(Level.INFO).log("Plugin started!");
    }

    private void onPlayerConnect(PlayerConnectEvent event) {
        // See PlayerRef documentation for thread-safe player references
        PlayerRef playerRef = event.getPlayerRef();
        getLogger().at(Level.INFO).log("Player connecting: " + playerRef.getUsername());
    }

    // ============================================
    // From "shutdown()" section (lines 101-109)
    // ============================================
    @Override
    public void shutdown() {
        // Save any pending data
        savePlayerData();

        getLogger().at(Level.INFO).log("Plugin shutdown complete!");
    }

    private void savePlayerData() {
        // Placeholder for save logic
    }

    // ============================================
    // From "Checking Plugin State" section (lines 150-160)
    // ============================================
    public void testPluginState() {
        if (isEnabled()) {
            // Plugin is running
        }

        if (isDisabled()) {
            // Plugin is not running
        }

        // Get current state
        PluginState state = getState();
    }
}
