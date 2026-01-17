package org.example.docs.events;

// Example from: hytale-docs/content/events/async-events.en.md
// This file tests that ALL async events documentation examples compile correctly

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.logger.HytaleLogger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

/**
 * Tests async-events.en.md documentation
 *
 * IMPORTANT NOTE:
 * - PlayerChatEvent implements IAsyncEvent<String> - it has a String key
 * - Therefore, you MUST use registerAsyncGlobal() not registerAsync()
 * - The simple registerAsync(Class, handler) only works for Void key events
 */
public class AsyncEventsExample {

    // ============================================
    // From "Registering Async Handlers" section
    // CORRECTION: Must use registerAsyncGlobal() for PlayerChatEvent
    // ============================================
    public void registerAsyncHandlers(EventRegistry eventRegistry) {
        // PlayerChatEvent has String key - MUST use registerAsyncGlobal()
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future.thenApply(event -> {
                // This runs asynchronously
                String filtered = filterContent(event.getContent());
                event.setContent(filtered);
                return event;
            });
        });
    }

    // ============================================
    // From "With Priority" section
    // ============================================
    public void registerWithPriority(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(
            EventPriority.EARLY,
            PlayerChatEvent.class,
            future -> future.thenApply(event -> {
                // Runs early in async chain
                return event;
            })
        );
    }

    // ============================================
    // From "Sequential Operations" section
    // ============================================
    public void sequentialOperations(EventRegistry eventRegistry, HytaleLogger logger) {
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future
                .thenApply(event -> {
                    // Step 1: Filter content
                    event.setContent(filterProfanity(event.getContent()));
                    return event;
                })
                .thenApply(event -> {
                    // Step 2: Add formatting
                    event.setContent(addChatFormatting(event.getContent()));
                    return event;
                })
                .thenApply(event -> {
                    // Step 3: Log
                    logChatMessage(event.getSender(), event.getContent());
                    return event;
                });
        });
    }

    // ============================================
    // From "Parallel Operations" section
    // ============================================
    public void parallelOperations(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future.thenCompose(event -> {
                // Start multiple async operations in parallel
                CompletableFuture<Boolean> spamCheckFuture =
                    CompletableFuture.supplyAsync(() -> checkForSpam(event.getContent()));

                CompletableFuture<Boolean> linkCheckFuture =
                    CompletableFuture.supplyAsync(() -> checkForLinks(event.getContent()));

                // Combine results
                return spamCheckFuture.thenCombine(linkCheckFuture, (isSpam, hasLinks) -> {
                    if (isSpam || hasLinks) {
                        event.setCancelled(true);
                    }
                    return event;
                });
            });
        });
    }

    // ============================================
    // From "Error Handling" section
    // ============================================
    public void errorHandling(EventRegistry eventRegistry, HytaleLogger logger) {
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future
                .thenApply(event -> {
                    // May throw exception
                    riskyOperation(event);
                    return event;
                })
                .exceptionally(throwable -> {
                    // Handle error
                    logger.at(Level.SEVERE).log("Async event failed: " + throwable.getMessage());
                    return null;  // Event will be skipped
                });
        });
    }

    // ============================================
    // From "Switching to Main Thread" section
    // ============================================
    public void switchToMainThread(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future.thenApply(event -> {
                // Async: Check external database
                boolean isMuted = checkMuteStatus(event.getSender().getUuid());

                if (isMuted) {
                    event.setCancelled(true);

                    // Schedule world thread work for player notification
                    World world = Universe.get().getWorld(event.getSender().getWorldUuid());
                    if (world != null) {
                        world.execute(() -> {
                            event.getSender().sendMessage(Message.raw("You are muted!"));
                        });
                    }
                }

                return event;
            });
        });
    }

    // ============================================
    // From "Complete Chat Handler Example" section
    // ============================================
    public static class ChatPlugin extends JavaPlugin {

        public ChatPlugin(JavaPluginInit init) {
            super(init);
        }

        @Override
        public void start() {
            // Early priority: Content filtering
            getEventRegistry().registerAsyncGlobal(
                EventPriority.EARLY,
                PlayerChatEvent.class,
                this::filterContent
            );

            // Normal priority: Standard processing
            getEventRegistry().registerAsyncGlobal(
                PlayerChatEvent.class,
                this::processChat
            );

            // Late priority: Logging
            getEventRegistry().registerAsyncGlobal(
                EventPriority.LATE,
                PlayerChatEvent.class,
                this::logChat
            );
        }

        private CompletableFuture<PlayerChatEvent> filterContent(
                CompletableFuture<PlayerChatEvent> future) {
            return future.thenApply(event -> {
                String content = event.getContent();

                // Filter profanity
                String filtered = filterProfanityStatic(content);
                if (!filtered.equals(content)) {
                    event.setContent(filtered);
                }

                return event;
            });
        }

        private CompletableFuture<PlayerChatEvent> processChat(
                CompletableFuture<PlayerChatEvent> future) {
            return future.thenApply(event -> {
                if (event.isCancelled()) {
                    return event;
                }

                PlayerRef sender = event.getSender();

                // Custom formatter with rank prefix
                event.setFormatter((playerRef, msg) -> {
                    String prefix = getRankPrefix(playerRef);
                    return Message.raw(prefix + playerRef.getUsername() + ": " + msg);
                });

                return event;
            });
        }

        private CompletableFuture<PlayerChatEvent> logChat(
                CompletableFuture<PlayerChatEvent> future) {
            return future.thenApply(event -> {
                if (!event.isCancelled()) {
                    logToDatabase(
                        event.getSender().getUuid(),
                        event.getContent(),
                        System.currentTimeMillis()
                    );
                }
                return event;
            });
        }

        // Stubs for methods used in the example
        private static String filterProfanityStatic(String content) { return content; }
        private static String getRankPrefix(PlayerRef ref) { return "[Player] "; }
        private static void logToDatabase(java.util.UUID uuid, String content, long time) {}
    }

    // ============================================
    // From "Database Integration Example" section
    // ============================================
    public static class ChatDatabasePlugin extends JavaPlugin {

        private final ExecutorService dbExecutor = Executors.newFixedThreadPool(4);
        private Database database = null;  // Stub

        public ChatDatabasePlugin(JavaPluginInit init) {
            super(init);
        }

        @Override
        public void start() {
            getEventRegistry().registerAsyncGlobal(PlayerChatEvent.class, future -> {
                return future.thenCompose(event -> {
                    // Run database check on dedicated thread pool
                    return CompletableFuture.supplyAsync(() -> {
                        try {
                            // Check if player is muted in database
                            boolean muted = database.isPlayerMuted(event.getSender().getUuid());
                            if (muted) {
                                event.setCancelled(true);
                            }
                            return event;
                        } catch (Exception e) {
                            getLogger().at(Level.SEVERE).log("Database error: " + e.getMessage());
                            return event;  // Allow message on DB error
                        }
                    }, dbExecutor);
                });
            });
        }

        @Override
        public void shutdown() {
            dbExecutor.shutdown();
        }

        // Stub interface
        private interface Database {
            boolean isPlayerMuted(java.util.UUID uuid);
        }
    }

    // ============================================
    // From "Best Practices" safe pattern section
    // ============================================
    public void safePatternExample(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(PlayerChatEvent.class, future -> {
            return future.thenApply(event -> {
                // Async work here...
                String processed = processMessage(event.getContent());
                event.setContent(processed);

                // Safe player notification via PlayerRef
                PlayerRef sender = event.getSender();
                World world = Universe.get().getWorld(sender.getWorldUuid());
                if (world != null) {
                    world.execute(() -> {
                        sender.sendMessage(Message.raw("Message processed"));
                    });
                }

                return event;
            });
        });
    }

    // Stub methods used in examples
    private String filterContent(String content) { return content; }
    private String filterProfanity(String content) { return content; }
    private String addChatFormatting(String content) { return content; }
    private void logChatMessage(PlayerRef sender, String content) {}
    private boolean checkForSpam(String content) { return false; }
    private boolean checkForLinks(String content) { return false; }
    private void riskyOperation(PlayerChatEvent event) {}
    private boolean checkMuteStatus(java.util.UUID uuid) { return false; }
    private String processMessage(String content) { return content; }
}
