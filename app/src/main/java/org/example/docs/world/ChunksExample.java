package org.example.docs.world;

// Example from: hytale-docs/content/world/chunks.en.md
// Tests the chunks documentation examples
//
// FINDINGS:
// - Vector3d uses public fields x, y, z OR getX(), getY(), getZ() - NOT x(), y(), z()
// - Vector3i uses getX(), getY(), getZ() - NOT x(), y(), z()
// - Player.getPosition() does NOT exist - use PlayerRef.getTransform().getPosition()
// - Vector2i uses getX(), getY() - NOT x(), y()

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.math.vector.Vector2i;
import com.hypixel.hytale.math.vector.Transform;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Tests chunks.en.md documentation
 *
 * IMPORTANT:
 * - Player.getPosition() DOESN'T EXIST - use PlayerRef.getTransform().getPosition()
 * - Vector3d uses x, y, z fields or getX(), getY(), getZ() - NOT x(), y(), z()
 * - Vector3i uses getX(), getY(), getZ() - NOT x(), y(), z()
 */
public class ChunksExample extends JavaPlugin {

    public ChunksExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // =============================================
        // Chunk Basics
        // =============================================
        World world = Universe.get().getWorld("default");
        int x = 100, y = 64, z = 200;

        // Access blocks within a chunk through the World API
        BlockType blockType = world.getBlockType(x, y, z);

        // =============================================
        // Chunk Coordinates
        // =============================================
        int blockX = 100, blockZ = 200;

        // Convert block coordinates to chunk coordinates
        int chunkX = blockX >> 4;  // Divide by 16
        int chunkZ = blockZ >> 4;

        // Convert chunk coordinates to block coordinates (corner)
        int startBlockX = chunkX << 4;  // Multiply by 16
        int startBlockZ = chunkZ << 4;

        // =============================================
        // Chunk Loading - CORRECTED
        // =============================================
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();

            // CORRECT: Get position from PlayerRef.getTransform()
            // Player.getPosition() does NOT exist!
            Transform transform = playerRef.getTransform();
            if (transform != null) {
                Vector3d pos = transform.getPosition();
                // Vector3d uses getX(), getY(), getZ() - NOT x(), y(), z()
                int pChunkX = (int) pos.getX() >> 4;
                int pChunkZ = (int) pos.getZ() >> 4;

                getLogger().at(Level.INFO).log("Player at chunk: " + pChunkX + ", " + pChunkZ);
            }
        });
    }

    // =============================================
    // Working with Chunks
    // =============================================
    public void iterateChunkBlocks(World world, int chunkX, int chunkZ) {
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;

        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                for (int y = 0; y < 256; y++) {
                    BlockType blockType = world.getBlockType(x, y, z);
                    // Process block...
                }
            }
        }
    }

    public void processChunk(World world, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = baseX + x;
                int worldZ = baseZ + z;
                // Process...
            }
        }
    }

    // =============================================
    // Async chunk processing - CORRECTED
    // =============================================
    public void processChunksAsync(PlayerRef playerRef, World world) {
        CompletableFuture.runAsync(() -> {
            // Heavy chunk processing here
            Map<Vector3i, String> results = new HashMap<>();
            // ... process

            // Return to world thread to apply results
            world.execute(() -> {
                for (var entry : results.entrySet()) {
                    Vector3i pos = entry.getKey();
                    // CORRECT: Vector3i uses getX(), getY(), getZ()
                    world.setBlock(pos.getX(), pos.getY(), pos.getZ(), entry.getValue());
                }
                playerRef.sendMessage(Message.raw("Chunk processing complete!"));
            });
        });
    }

    // =============================================
    // Get chunk coords from player - CORRECTED
    // =============================================
    public Vector2i getChunkCoords(PlayerRef playerRef) {
        // CORRECT: Use PlayerRef.getTransform() - Player.getPosition() doesn't exist!
        Transform transform = playerRef.getTransform();
        if (transform == null) {
            return new Vector2i(0, 0);
        }

        Vector3d pos = transform.getPosition();
        // CORRECT: Vector3d uses getX(), getZ() - NOT x(), z()
        int chunkX = (int) pos.getX() >> 4;
        int chunkZ = (int) pos.getZ() >> 4;
        return new Vector2i(chunkX, chunkZ);
    }
}
