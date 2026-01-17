package org.example.docs.world;

// Example from: hytale-docs/content/world/blocks.en.md
// Tests the blocks documentation examples
//
// FINDINGS:
// - Vector3i uses getX(), getY(), getZ() - NOT x(), y(), z()
// - Rotation values are None, Ninety, OneEighty, TwoSeventy - NOT North, East, etc.
// - World does NOT implement BlockAccessor directly - placeBlock is on WorldChunk
// - For placeBlock with rotation, you MUST get the chunk first:
//     WorldChunk chunk = world.getChunk(ChunkUtil.indexChunkFromBlock(x, z));
//     chunk.placeBlock(x, y, z, "block_key", rotation...);
// - World-level methods available: setBlock, getBlock, breakBlock, getBlockType

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.Rotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.BlockMaterial;

import java.util.logging.Level;

/**
 * Tests blocks.en.md documentation
 */
public class BlocksExample extends JavaPlugin {

    public BlocksExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // =============================================
        // Block Events
        // =============================================

        // BreakBlockEvent
        getEventRegistry().register(BreakBlockEvent.class, event -> {
            Vector3i position = event.getTargetBlock();
            BlockType blockType = event.getBlockType();

            getLogger().at(Level.INFO).log("Block broken at " + position);

            // Cancel if needed
            // event.setCancelled(true);
        });

        // PlaceBlockEvent
        getEventRegistry().register(PlaceBlockEvent.class, event -> {
            Vector3i position = event.getTargetBlock();
            RotationTuple rotation = event.getRotation();

            getLogger().at(Level.INFO).log("Block placed at " + position);

            // Cancel if needed
            // event.setCancelled(true);
        });

        // DamageBlockEvent
        getEventRegistry().register(DamageBlockEvent.class, event -> {
            Vector3i position = event.getTargetBlock();
            BlockType blockType = event.getBlockType();

            // Cancel to prevent damage
            // event.setCancelled(true);
        });
    }

    // =============================================
    // Block manipulation examples
    // =============================================
    public void blockManipulationExamples(World world) {
        int x = 100, y = 64, z = 200;

        // Get block ID at position
        int blockId = world.getBlock(x, y, z);
        int blockIdVec = world.getBlock(new Vector3i(x, y, z));

        // Get BlockType at position
        BlockType blockType = world.getBlockType(x, y, z);
        BlockType blockTypeVec = world.getBlockType(new Vector3i(x, y, z));

        // Check if block is empty
        if (blockType == BlockType.EMPTY) {
            // Air or empty space
        }

        // Set block by block type key
        world.setBlock(x, y, z, "stone");
        world.setBlock(x, y, z, "oak_planks", 0);

        // Set block by BlockType object - use getId() to get the key string
        BlockType stone = BlockType.getAssetMap().getAsset("stone");
        if (stone != null) {
            world.setBlock(x, y, z, stone.getId());
        }

        // Get block ID index (useful for internal operations)
        int stoneId = BlockType.getAssetMap().getIndex("stone");
        // NOTE: World.setBlock takes a String blockTypeKey, NOT a block ID int
        // Use the string key directly:
        world.setBlock(x, y, z, "stone");

        // Place block with rotation
        // NOTE: placeBlock is on WorldChunk (BlockAccessor), NOT on World directly!
        // Must get the chunk first
        WorldChunk chunk = world.getChunk(ChunkUtil.indexChunkFromBlock(x, z));
        if (chunk != null) {
            // Rotation values are None, Ninety, OneEighty, TwoSeventy
            chunk.placeBlock(x, y, z, "oak_log",
                Rotation.Ninety,   // yaw (90 degrees)
                Rotation.None,     // pitch
                Rotation.None      // roll
            );

            // Place with rotation tuple
            chunk.placeBlock(x, y, z, "oak_log",
                RotationTuple.of(Rotation.Ninety, Rotation.None, Rotation.None),
                0,      // settings
                true    // validatePlacement
            );
        }

        // Break block (requires settings parameter)
        world.breakBlock(x, y, z, 0);  // 0 = default settings

        // Block interaction state
        BlockType currentBlock = world.getBlockType(x, y, z);
        if (currentBlock != null) {
            world.setBlockInteractionState(
                new Vector3i(x, y, z),
                currentBlock,
                "open"
            );
        }
    }

    // =============================================
    // BlockType asset access
    // =============================================
    public void blockTypeExamples() {
        // Get block type by ID
        BlockType blockType = BlockType.getAssetMap().getAsset("stone");

        if (blockType != null) {
            // Get block ID
            String blockId = blockType.getId();

            // Get material
            BlockMaterial material = blockType.getMaterial();
        }

        // Get block ID index
        int blockIndex = BlockType.getAssetMap().getIndex("stone");

        // Get block from index
        BlockType fromIndex = BlockType.getAssetMap().getAsset(blockIndex);
    }

    // =============================================
    // Utility methods
    // NOTE: Uses getX(), getY(), getZ() - NOT x(), y(), z()
    // =============================================
    public boolean containsBlockType(World world, Vector3i min, Vector3i max, String blockTypeKey) {
        for (int x = min.getX(); x <= max.getX(); x++) {
            for (int y = min.getY(); y <= max.getY(); y++) {
                for (int z = min.getZ(); z <= max.getZ(); z++) {
                    BlockType block = world.getBlockType(x, y, z);
                    if (block != null && block.getId().equals(blockTypeKey)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void fillArea(World world, Vector3i min, Vector3i max, String blockTypeKey) {
        for (int x = min.getX(); x <= max.getX(); x++) {
            for (int y = min.getY(); y <= max.getY(); y++) {
                for (int z = min.getZ(); z <= max.getZ(); z++) {
                    world.setBlock(x, y, z, blockTypeKey);
                }
            }
        }
    }
}
