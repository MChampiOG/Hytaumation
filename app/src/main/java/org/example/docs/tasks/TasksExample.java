package org.example.docs.tasks;

// Example from: hytale-docs/content/tasks/_index.en.md, task-registry.en.md, async-operations.en.md
// Tests the Tasks documentation examples
//
// FINDINGS:
// - TaskRegistry API is correctly documented: registerTask(CompletableFuture<Void>) and registerTask(ScheduledFuture<Void>)
// - Documentation correctly warns that runAsync(), runLater(), runRepeating() do NOT exist
// - Standard Java concurrency (CompletableFuture, ScheduledExecutorService) is the correct approach

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.task.TaskRegistration;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Tests Tasks documentation
 */
public class TasksExample extends JavaPlugin {

    private ScheduledExecutorService scheduler;

    public TasksExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // Register player connect event for async data loading demo
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            World world = event.getWorld();
            loadPlayerData(playerRef, world);
        });
    }

    @Override
    protected void start() {
        // Create scheduler for repeating tasks
        scheduler = Executors.newSingleThreadScheduledExecutor();

        // Schedule auto-save every 5 minutes
        @SuppressWarnings("unchecked")
        ScheduledFuture<Void> saveTask = (ScheduledFuture<Void>) scheduler.scheduleAtFixedRate(
            () -> {
                saveAllData();
                getLogger().at(Level.INFO).log("Auto-save complete");
            },
            5, // Initial delay
            5, // Period
            TimeUnit.MINUTES
        );

        // Register for tracking
        getTaskRegistry().registerTask(saveTask);
    }

    @Override
    protected void shutdown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }

    // =============================================
    // Basic Async Pattern - CORRECT
    // =============================================
    public void basicAsyncExample(Player player) {
        PlayerRef playerRef = player.getPlayerRef();
        World world = player.getWorld();

        CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
            // This runs on a background thread
            // Do heavy work here
            String result = "Heavy computation result";

            // Return to world thread for game state changes
            world.execute(() -> {
                playerRef.sendMessage(Message.raw("Result: " + result));
            });
        });

        // Register with TaskRegistry for tracking
        getTaskRegistry().registerTask(task);
    }

    // =============================================
    // Delayed Task - CORRECT
    // =============================================
    public void delayedTaskExample(PlayerRef playerRef, World world) {
        // Run after 3 seconds
        CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS)
            .execute(() -> {
                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("3 seconds have passed!"));
                });
            });
    }

    // =============================================
    // Async Data Loading - CORRECT
    // =============================================
    public void loadPlayerData(PlayerRef playerRef, World world) {
        CompletableFuture.runAsync(() -> {
            // Load from database (blocking I/O is OK here)
            String data = simulateDatabaseLoad(playerRef.getUuid());

            // Return to world thread for game state changes
            world.execute(() -> {
                Ref<EntityStore> ref = playerRef.getReference();
                if (ref != null && ref.isValid()) {
                    playerRef.sendMessage(Message.raw("Data loaded: " + data));
                }
            });
        });
    }

    // =============================================
    // Countdown Timer - CORRECT
    // =============================================
    public void startCountdown(PlayerRef playerRef, int seconds) {
        World world = Universe.get().getWorld(playerRef.getWorldUuid());
        if (world == null) return;

        AtomicInteger remaining = new AtomicInteger(seconds);

        ScheduledExecutorService countdownScheduler = Executors.newSingleThreadScheduledExecutor();
        countdownScheduler.scheduleAtFixedRate(() -> {
            int count = remaining.decrementAndGet();

            world.execute(() -> {
                if (count > 0) {
                    playerRef.sendMessage(Message.raw("Starting in: " + count));
                } else {
                    playerRef.sendMessage(Message.raw("Go!"));
                    countdownScheduler.shutdown();
                }
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    // =============================================
    // Thread-Safe Collections - CORRECT
    // =============================================
    private final Map<UUID, String> playerData = new ConcurrentHashMap<>();
    private final java.util.Set<UUID> processing = ConcurrentHashMap.newKeySet();

    public void processPlayer(PlayerRef playerRef, World world) {
        UUID uuid = playerRef.getUuid();

        // Prevent duplicate processing
        if (!processing.add(uuid)) {
            return;  // Already processing
        }

        CompletableFuture.runAsync(() -> {
            try {
                String data = simulateHeavyComputation(uuid);
                playerData.put(uuid, data);

                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("Processing complete!"));
                });
            } finally {
                processing.remove(uuid);
            }
        });
    }

    // =============================================
    // Error Handling - CORRECT
    // =============================================
    public void safeAsyncOperation(PlayerRef playerRef, World world) {
        CompletableFuture.runAsync(() -> {
            try {
                riskyOperation(playerRef.getUuid());

                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("Operation successful!"));
                });
            } catch (Exception e) {
                getLogger().at(Level.SEVERE).log("Async operation failed: " + e.getMessage());

                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("Operation failed. Please try again."));
                });
            }
        });
    }

    // =============================================
    // Chaining Async Operations - CORRECT
    // =============================================
    public void chainedOperations(PlayerRef playerRef, World world) {
        CompletableFuture
            .supplyAsync(() -> {
                // First async operation
                return fetchFromDatabase(playerRef.getUuid());
            })
            .thenApplyAsync(data -> {
                // Second async operation
                return processData(data);
            })
            .thenAccept(result -> {
                // Return to world thread with final result
                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("Final result: " + result));
                });
            })
            .exceptionally(e -> {
                getLogger().at(Level.SEVERE).log("Chain failed: " + e.getMessage());
                world.execute(() -> {
                    playerRef.sendMessage(Message.raw("Operation failed."));
                });
                return null;
            });
    }

    // Helper methods
    private void saveAllData() { }
    private String simulateDatabaseLoad(UUID uuid) { return "data"; }
    private String simulateHeavyComputation(UUID uuid) { return "result"; }
    private void riskyOperation(UUID uuid) throws Exception { }
    private String fetchFromDatabase(UUID uuid) { return "data"; }
    private String processData(String data) { return "processed"; }
}
