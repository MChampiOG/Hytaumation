package org.example.docs.world;

// Example from: hytale-docs/content/world/player-refs.en.md
// Tests the PlayerRef documentation examples
//
// FINDINGS:
// - PlayerRef.getName() does NOT exist - use getUsername()
// - PlayerRef.getPlayer() does NOT exist
// - PlayerRef.sendMessage(Message) exists directly, not via getPlayer()
// - Player.getPlayerRef() EXISTS

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.component.Ref;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests player-refs.en.md documentation
 */
public class PlayerRefsExample extends JavaPlugin {
    private final Map<UUID, PlayerData> playerData = new ConcurrentHashMap<>();

    public PlayerRefsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // =============================================
        // Getting a PlayerRef - CORRECT
        // =============================================
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef ref = event.getPlayerRef();

            // PlayerRef methods that EXIST:
            UUID uuid = ref.getUuid();
            String name = ref.getUsername();  // NOT getName()!

            // sendMessage is DIRECT on PlayerRef
            ref.sendMessage(Message.raw("Welcome!"));

            // Get entity reference
            Ref<EntityStore> entityRef = ref.getReference();

            // Check validity
            boolean valid = ref.isValid();

            // Store player data
            playerData.put(ref.getUuid(), new PlayerData(ref));
        });

        // Disconnect handling
        getEventRegistry().register(PlayerDisconnectEvent.class, event -> {
            playerData.remove(event.getPlayerRef().getUuid());
        });
    }

    // =============================================
    // World PlayerRefs - CORRECT
    // =============================================
    public void worldPlayerRefs() {
        World world = Universe.get().getWorld("default");
        if (world != null) {
            // Get all player refs in this world
            Collection<PlayerRef> playerRefs = world.getPlayerRefs();

            // Get all active players (returns List, not Collection)
            List<Player> players = world.getPlayers();
        }
    }

    // =============================================
    // Cross-World Messaging - CORRECT
    // =============================================
    public void sendGlobalMessage(PlayerRef ref, String message) {
        // PlayerRef.sendMessage handles cross-world messaging directly
        ref.sendMessage(Message.raw(message));
    }

    public void broadcastAll(String message) {
        Message msg = Message.raw(message);
        for (World world : Universe.get().getWorlds().values()) {
            for (PlayerRef ref : world.getPlayerRefs()) {
                ref.sendMessage(msg);
            }
        }
    }

    // Simple player data class
    static class PlayerData {
        private final PlayerRef playerRef;
        private int score;

        public PlayerData(PlayerRef ref) {
            this.playerRef = ref;
        }

        public void addScore(int amount) {
            this.score += amount;
            playerRef.sendMessage(Message.raw("Score: " + score));
        }
    }
}
