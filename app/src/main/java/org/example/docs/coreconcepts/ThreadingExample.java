package org.example.docs.coreconcepts;

// Example from: hytale-docs/content/core-concepts/threading.en.md
// This file tests that ALL threading documentation examples compile correctly

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Tests ALL threading.en.md documentation examples
 */
public class ThreadingExample {

    // ============================================
    // From "Per-World Threading" section (lines 17-25)
    // ============================================
    public void perWorldThreadingExample(Player player) {
        BlockType blockType = null;  // Placeholder
        Object position = null;  // Placeholder

        World world = player.getWorld();

        // Check if we're on this world's thread
        if (world.isInThread()) {
            // Safe to modify world state
            // world.setBlock(position, blockType);
        }
    }

    // ============================================
    // From "Async Operations" section (lines 35-49)
    // Note: Fixed to use PlayerRef.sendMessage() instead of getPlayer()
    // ============================================
    public void asyncOperationsExample(Player player) {
        PlayerRef ref = player.getPlayerRef();
        World world = player.getWorld();

        CompletableFuture.supplyAsync(() -> {
            // This runs on a worker thread
            return loadDataFromDatabase(ref.getUuid());
        }).thenAccept(data -> {
            // PlayerRef.sendMessage() is thread-safe
            ref.sendMessage(Message.raw("Data loaded: " + data));
        });
    }

    private String loadDataFromDatabase(UUID uuid) {
        return "sample data";
    }

    // ============================================
    // From "PlayerRef" section (lines 63-80)
    // Note: Fixed - removed getWorld() and getPlayer() which don't exist
    // ============================================
    public void playerRefExample(Player player) {
        // Store reference (thread-safe)
        PlayerRef playerRef = player.getPlayerRef();

        // Safe to access on any thread:
        UUID uuid = playerRef.getUuid();
        String username = playerRef.getUsername();
        String language = playerRef.getLanguage();

        // Get current world UUID (may change if player switches worlds)
        UUID worldUuid = playerRef.getWorldUuid();

        // Send message directly (thread-safe)
        playerRef.sendMessage(Message.raw("Hello!"));

        // For ECS operations, get the entity reference
        Ref<EntityStore> entityRef = playerRef.getReference();  // null if not in world
    }

    // ============================================
    // From "Checking Thread Context" section (lines 84-94)
    // ============================================
    public void checkThreadContextExample(Player player) {
        World world = player.getWorld();

        // Check if on world's thread
        if (!world.isInThread()) {
            throw new IllegalStateException("Must be called from world thread!");
        }

        // Debug: print current thread
        System.out.println("Current thread: " + Thread.currentThread().getName());
    }

    // ============================================
    // From "Database Operations" section (lines 100-115)
    // Note: Fixed to use PlayerRef.sendMessage()
    // ============================================
    public void savePlayer(Player player) {
        PlayerRef ref = player.getPlayerRef();
        Object data = collectPlayerData(player);

        CompletableFuture.runAsync(() -> {
            // Runs on worker thread
            saveToDatabase(ref.getUuid(), data);
        }).thenRun(() -> {
            // Notify player (PlayerRef.sendMessage is thread-safe)
            ref.sendMessage(Message.raw("Saved!"));
        });
    }

    private Object collectPlayerData(Player player) { return null; }
    private void saveToDatabase(UUID uuid, Object data) {}

    // ============================================
    // From "Loading Data on Join" section (lines 120-138)
    // Note: Fixed to use Ref<EntityStore> instead of Player
    // ============================================
    public void loadingDataOnJoinExample(EventRegistry eventRegistry) {
        eventRegistry.register(PlayerConnectEvent.class, event -> {
            PlayerRef ref = event.getPlayerRef();
            World world = event.getWorld();

            CompletableFuture.supplyAsync(() -> {
                // Load data on worker thread
                return loadFromDatabase(ref.getUuid());
            }).thenAccept(data -> {
                if (world != null && data != null) {
                    world.execute(() -> {
                        // Back on world thread - safe to access ECS
                        Ref<EntityStore> entityRef = ref.getReference();
                        if (entityRef != null) {
                            applyData(entityRef, data);
                        }
                    });
                }
            });
        });
    }

    private Object loadFromDatabase(UUID uuid) { return null; }
    private void applyData(Ref<EntityStore> entityRef, Object data) {}

    // ============================================
    // From "Async Events" section (lines 143-156)
    // Note: PlayerChatEvent has String key, so use registerAsyncGlobal
    // ============================================
    public void asyncEventsExample(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(
            PlayerChatEvent.class,
            future -> future.thenApply(event -> {
                // This runs asynchronously
                // Can perform slow operations here
                String filtered = filterMessage(event.getContent());
                event.setContent(filtered);
                return event;
            })
        );
    }

    private String filterMessage(String content) {
        return content;
    }
}
