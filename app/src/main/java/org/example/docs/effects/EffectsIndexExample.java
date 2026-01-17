package org.example.docs.effects;

// Example from: hytale-docs/content/effects/_index.en.md
// Tests the Effects index page documentation examples
//
// FINDINGS:
// - Vector3d is from com.hypixel.hytale.math.vector.Vector3d, NOT org.joml
// - store.getComponent needs a Store<EntityStore>, not EntityStore directly
// - player.getEntityRef() does NOT exist - use player.getReference()

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.math.vector.Vector3d;

/**
 * Tests Effects index documentation examples
 */
public class EffectsIndexExample extends JavaPlugin {

    public EffectsIndexExample(JavaPluginInit init) {
        super(init);
    }

    // =============================================
    // Quick Start: Spawning Particles
    // =============================================
    public void spawnParticleExample(Vector3d position, ComponentAccessor<EntityStore> componentAccessor) {
        // Spawn particles at a position
        ParticleUtil.spawnParticleEffect(
            "explosion_small",           // Particle system ID
            position,                    // Vector3d position
            componentAccessor
        );
    }

    // =============================================
    // Quick Start: Adding Dynamic Light
    // =============================================
    public void dynamicLightExample(Ref<EntityStore> entityRef, ComponentAccessor<EntityStore> componentAccessor) {
        // Create a colored light (radius, R, G, B)
        ColorLight light = new ColorLight(
            (byte) 15,   // Radius
            (byte) 255,  // Red
            (byte) 100,  // Green
            (byte) 50    // Blue
        );

        // Add to entity
        DynamicLight dynamicLight = new DynamicLight(light);
        componentAccessor.putComponent(entityRef, DynamicLight.getComponentType(), dynamicLight);
    }

    // =============================================
    // Quick Start: Applying Entity Effects
    // NOTE: Documentation uses store.getComponent() but EntityStore != Store<EntityStore>
    // The actual API requires Store<EntityStore> which is obtained from EntityStore.getStore()
    // =============================================
    public void entityEffectExample(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        // Get effect controller
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        // Apply effect
        EntityEffect effect = EntityEffect.getAssetMap().getAsset("fire_resistance");
        if (controller != null && effect != null) {
            controller.addEffect(entityRef, effect, componentAccessor);
        }
    }
}
