package org.example.docs.world;

// Example from: hytale-docs/content/world/universe-and-worlds.en.md
// Tests the universe and worlds documentation examples
//
// FINDINGS:
// - universe.hasWorld() does NOT exist - use universe.getWorld(name) != null
// - world.getEntities() does NOT exist on World
// - world.setBlock(x, y, z, blockType) wrong - takes String, not BlockType
// - world.getSpawnPoint() does NOT exist - access via WorldConfig.getSpawnProvider()
// - world.getPlayers() returns List<Player>, not Collection<Player>

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.math.vector.Vector3i;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

/**
 * Tests universe-and-worlds.en.md documentation
 */
public class UniverseWorldsExample extends JavaPlugin {

    public UniverseWorldsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // =============================================
        // Universe - CORRECT patterns
        // =============================================
        Universe universe = Universe.get();

        // Get specific world
        World world = universe.getWorld("default");

        // Get all worlds
        Map<String, World> worlds = universe.getWorlds();

        // Check if world exists - CORRECT way (hasWorld doesn't exist!)
        if (universe.getWorld("creative") != null) {
            // World exists
        }

        // =============================================
        // World - CORRECT patterns
        // =============================================
        if (world != null) {
            // Get world name
            String name = world.getName();

            // Get all players - returns List<Player>, not Collection<Player>
            List<Player> players = world.getPlayers();

            // Get player refs
            Collection<PlayerRef> playerRefs = world.getPlayerRefs();

            // NOTE: world.getEntities() does NOT exist on World!
            // Entities are accessed through EntityStore
        }

        // =============================================
        // World Operations - CORRECT patterns
        // =============================================
        if (world != null) {
            int x = 100, y = 64, z = 200;

            // Get block at position
            BlockType blockType = world.getBlockType(x, y, z);
            BlockType blockTypeVec = world.getBlockType(new Vector3i(x, y, z));

            // Set block - takes String, NOT BlockType!
            world.setBlock(x, y, z, "stone");

            // If you have a BlockType, use getId()
            if (blockType != null) {
                world.setBlock(x, y, z, blockType.getId());
            }

            // NOTE: world.getSpawnPoint() does NOT exist directly!
            // Access spawn via: world.getWorldConfig().getSpawnProvider()
        }

        // =============================================
        // World from Event - CORRECT
        // =============================================
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            World eventWorld = event.getWorld();  // Can be null!

            if (eventWorld != null) {
                getLogger().at(Level.INFO).log("Player joined world: " + eventWorld.getName());
            }
        });
    }
}
