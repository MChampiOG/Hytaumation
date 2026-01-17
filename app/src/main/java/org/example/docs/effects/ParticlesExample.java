package org.example.docs.effects;

// Example from: hytale-docs/content/effects/particles.en.md
// Tests the Particles documentation examples
//
// FINDINGS (DOCUMENTED CODE HAS ISSUES):
// - Vector3d is from com.hypixel.hytale.math.vector.Vector3d, NOT org.joml
// - event.getPosition().x() - Vector3i uses getX(), not x() (but also has public fields x,y,z)
// - target.getPosition() - Entity doesn't have getPosition() directly
// - player.getPosition() - Player doesn't have getPosition()
// - player.getUuid() - should be player.getPlayerRef().getUuid()

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.asset.type.particle.config.ParticleSystem;
import com.hypixel.hytale.server.core.asset.type.particle.config.ParticleSpawner;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * Tests Particles documentation examples
 */
public class ParticlesExample extends JavaPlugin {

    private ComponentAccessor<EntityStore> componentAccessor;

    public ParticlesExample(JavaPluginInit init) {
        super(init);
    }

    // =============================================
    // Basic Spawn (DOCUMENTED - CORRECT)
    // =============================================
    public void basicSpawn(Vector3d position) {
        ParticleUtil.spawnParticleEffect(
            "explosion_small",
            position,
            componentAccessor
        );
    }

    // =============================================
    // Spawn for specific players (DOCUMENTED - CORRECT)
    // =============================================
    public void spawnForPlayers(Vector3d position, List<Ref<EntityStore>> playerRefs) {
        ParticleUtil.spawnParticleEffect(
            "magic_trail",
            position,
            playerRefs,
            componentAccessor
        );
    }

    // =============================================
    // Advanced: With source entity reference (DOCUMENTED - CORRECT)
    // =============================================
    public void advancedSpawn(Vector3d position, Ref<EntityStore> sourceEntityRef, List<Ref<EntityStore>> playerRefs) {
        ParticleUtil.spawnParticleEffect(
            "attack_swing",
            position,
            sourceEntityRef,
            playerRefs,
            componentAccessor
        );
    }

    // =============================================
    // Accessing Particle Assets (DOCUMENTED - CORRECT)
    // =============================================
    public void accessAssets() {
        ParticleSystem system = ParticleSystem.getAssetMap().getAsset("explosion_large");
        ParticleSpawner spawner = ParticleSpawner.getAssetMap().getAsset("fire_spawner");
    }

    // =============================================
    // Event-Based Particles: Block Break
    // DOCUMENTED CODE HAS ISSUE:
    // event.getPosition().x() should work since Vector3i has public field x
    // But documentation uses x() method which doesn't exist
    // CORRECT: Use .x, .y, .z public fields OR getX(), getY(), getZ()
    // =============================================
    public void onBlockBreak(BreakBlockEvent event) {
        // CORRECTED: Use getTargetBlock(), not getPosition()
        Vector3i blockPos = event.getTargetBlock();

        // Use public fields x, y, z
        Vector3d pos = new Vector3d(
            blockPos.x + 0.5,
            blockPos.y + 0.5,
            blockPos.z + 0.5
        );

        ParticleUtil.spawnParticleEffect(
            "block_break_particles",
            pos,
            componentAccessor
        );
    }

    // =============================================
    // Aura Manager - CORRECTED
    // player.getUuid() should be player.getPlayerRef().getUuid()
    // player.getPosition() doesn't exist
    // =============================================
    private final Map<UUID, Boolean> activeAuras = new HashMap<>();

    public void enableAura(Player player) {
        // CORRECTED: Use player.getPlayerRef().getUuid()
        activeAuras.put(player.getPlayerRef().getUuid(), true);
    }

    // NOTE: Tick-based aura spawning would need to get player position
    // from TransformComponent, not from player.getPosition()

    // =============================================
    // Efficient spawning pattern (DOCUMENTED - CORRECT pattern)
    // =============================================
    public void spawnEfficiently(Vector3d position, List<Ref<EntityStore>> nearbyPlayerRefs) {
        if (!nearbyPlayerRefs.isEmpty()) {
            ParticleUtil.spawnParticleEffect(
                "my_effect",
                position,
                nearbyPlayerRefs,
                componentAccessor
            );
        }
    }
}
