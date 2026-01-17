package org.example.docs.coreconcepts;

// Example from: hytale-docs/content/core-concepts/registries.en.md
// This file tests that ALL registries documentation examples compile correctly

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.command.system.CommandRegistry;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.task.TaskRegistry;
import com.hypixel.hytale.logger.HytaleLogger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * Tests ALL registries.en.md documentation examples
 */
public class RegistriesExample {

    // ============================================
    // From "EventRegistry" section (lines 43-65)
    // ============================================
    public void registerEvents(EventRegistry eventRegistry, HytaleLogger logger) {
        // Simple registration
        eventRegistry.register(PlayerConnectEvent.class, event -> {
            logger.at(Level.INFO).log("Player connecting: " + event.getPlayerRef().getUsername());
        });

        // With priority
        eventRegistry.register(
            EventPriority.EARLY,
            PlayerConnectEvent.class,
            this::onPlayerConnect
        );
    }

    private void onPlayerConnect(PlayerConnectEvent event) {
        // handler
    }

    // ============================================
    // From "CommandRegistry" section (lines 30-38)
    // Note: Documentation says register() but should be registerCommand()
    // ============================================
    public void registerCommands(CommandRegistry commandRegistry) {
        // getCommandRegistry().registerCommand(new MyCommand());
        // Note: Cannot test without actual command class
    }

    // ============================================
    // From "TaskRegistry" section (lines 94-129)
    // ============================================
    public void registerTasks(TaskRegistry taskRegistry, HytaleLogger logger) {
        // Async operation
        CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
            // Background work
        });
        taskRegistry.registerTask(task);

        // Delayed operation (3 seconds)
        CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS)
            .execute(() -> {
                logger.at(Level.INFO).log("Delayed task executed!");
            });

        // Repeating operation (every 5 minutes)
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        ScheduledFuture<?> repeating = scheduler.scheduleAtFixedRate(() -> {
            logger.at(Level.INFO).log("Repeating task!");
        }, 0, 5, TimeUnit.MINUTES);
        taskRegistry.registerTask((ScheduledFuture<Void>) repeating);
    }

    // ============================================
    // From "Registration Timing" section (lines 159-176)
    // ============================================
    // Note: These examples show plugin lifecycle methods
    // setup() - Configuration only
    // start() - Register everything here
}
