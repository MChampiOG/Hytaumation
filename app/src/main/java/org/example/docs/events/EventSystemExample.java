package org.example.docs.events;

// Example from: hytale-docs/content/events/event-system.en.md
// This file tests that ALL events documentation examples compile correctly

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.logger.HytaleLogger;
import java.util.logging.Level;

/**
 * Tests event-system.en.md documentation
 *
 * IMPORTANT NOTE on Event Registration:
 * - Events with Void key (like PlayerConnectEvent) can use register(Class, Consumer)
 * - Events with other key types (like PlayerReadyEvent with String key) must use registerGlobal(Class, Consumer)
 */
public class EventSystemExample {

    public void registerEvents(EventRegistry eventRegistry, HytaleLogger logger) {
        // PlayerConnectEvent has Void key, can use simple register()
        eventRegistry.register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            logger.at(Level.INFO).log("Player connecting: " + playerRef.getUsername());
        });

        // PlayerReadyEvent has String key - MUST use registerGlobal()
        eventRegistry.registerGlobal(PlayerReadyEvent.class, event -> {
            Player player = event.getPlayer();
            logger.at(Level.INFO).log("Player ready: " + player.getDisplayName());
        });

        // PlayerDisconnectEvent - check its key type to determine which method to use
        eventRegistry.registerGlobal(PlayerDisconnectEvent.class, event -> {
            // Use event methods to access player info
        });

        // Register with specific priority (only works for Void key events)
        eventRegistry.register(EventPriority.EARLY, PlayerConnectEvent.class, event -> {
            // This runs before NORMAL priority handlers
        });
    }
}
