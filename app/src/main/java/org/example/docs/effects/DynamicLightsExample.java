package org.example.docs.effects;

// Example from: hytale-docs/content/effects/dynamic-lights.en.md
// Tests the Dynamic Lights documentation examples
//
// FINDINGS:
// - getTaskRegistry().schedule() does NOT exist - TaskRegistry only has registerTask()
// - ref.getPlayer() does NOT exist - PlayerRef doesn't have this method
// - player.getEntityRef() does NOT exist - use player.getReference()
// - Need to use standard Java concurrency for scheduling

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentDynamicLight;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Tests Dynamic Lights documentation examples
 */
public class DynamicLightsExample extends JavaPlugin {

    private ScheduledExecutorService scheduler;

    public DynamicLightsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void start() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    protected void shutdown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }

    // =============================================
    // ColorLight Structure (DOCUMENTED - CORRECT)
    // =============================================
    public void colorLightStructure() {
        ColorLight light = new ColorLight(
            (byte) 15,      // Radius (0-255)
            (byte) 255,     // Red (0-255)
            (byte) 100,     // Green (0-255)
            (byte) 50       // Blue (0-255)
        );
    }

    // =============================================
    // DynamicLight Component (DOCUMENTED - CORRECT)
    // =============================================
    public void addDynamicLight(Ref<EntityStore> entityRef, ComponentAccessor<EntityStore> componentAccessor) {
        ColorLight light = new ColorLight(
            (byte) 15,
            (byte) 255,
            (byte) 100,
            (byte) 50
        );

        DynamicLight dynamicLight = new DynamicLight(light);
        componentAccessor.putComponent(
            entityRef,
            DynamicLight.getComponentType(),
            dynamicLight
        );
    }

    // =============================================
    // PersistentDynamicLight Component (DOCUMENTED - CORRECT)
    // =============================================
    public void addPersistentLight(Ref<EntityStore> entityRef, ComponentAccessor<EntityStore> componentAccessor, ColorLight light) {
        PersistentDynamicLight persistentLight = new PersistentDynamicLight(light);
        componentAccessor.putComponent(
            entityRef,
            PersistentDynamicLight.getComponentType(),
            persistentLight
        );
    }

    // =============================================
    // Updating Light Properties (CORRECT - uses Store<EntityStore>)
    // =============================================
    public void updateLight(Ref<EntityStore> entityRef, Store<EntityStore> store) {
        DynamicLight dynamicLight = store.getComponent(
            entityRef,
            DynamicLight.getComponentType()
        );

        if (dynamicLight != null) {
            ColorLight newLight = new ColorLight(
                (byte) 20,
                (byte) 0,
                (byte) 255,
                (byte) 100
            );
            dynamicLight.setColorLight(newLight);
        }
    }

    // =============================================
    // Removing Light (DOCUMENTED - CORRECT)
    // =============================================
    public void removeLight(Ref<EntityStore> entityRef, ComponentAccessor<EntityStore> componentAccessor) {
        componentAccessor.removeComponent(
            entityRef,
            DynamicLight.getComponentType()
        );
    }

    // =============================================
    // Common Light Configurations (DOCUMENTED - CORRECT)
    // =============================================
    public void lightConfigurations() {
        ColorLight fireLight = new ColorLight((byte) 12, (byte) 255, (byte) 150, (byte) 50);
        ColorLight iceLight = new ColorLight((byte) 10, (byte) 100, (byte) 200, (byte) 255);
        ColorLight magicLight = new ColorLight((byte) 15, (byte) 200, (byte) 50, (byte) 255);
        ColorLight healLight = new ColorLight((byte) 10, (byte) 50, (byte) 255, (byte) 100);
    }

    // =============================================
    // Adding a Glow Effect to a Player - CORRECTED VERSION
    // DOCUMENTED CODE HAS ISSUES:
    // - ref.getPlayer() does NOT exist
    // - getTaskRegistry().schedule() does NOT exist
    // - player.getEntityRef() should be player.getReference()
    // =============================================
    public void addGlowEffectCorrected(Player player, ComponentAccessor<EntityStore> componentAccessor) {
        PlayerRef ref = player.getPlayerRef();
        World world = player.getWorld();

        ColorLight glow = new ColorLight(
            (byte) 8,
            (byte) 255,
            (byte) 215,
            (byte) 0
        );

        DynamicLight light = new DynamicLight(glow);
        // CORRECT: Use player.getReference() instead of player.getEntityRef()
        Ref<EntityStore> entityRef = player.getReference();
        componentAccessor.putComponent(
            entityRef,
            DynamicLight.getComponentType(),
            light
        );

        // CORRECT: Use standard Java scheduling instead of getTaskRegistry().schedule()
        scheduler.schedule(() -> {
            world.execute(() -> {
                // Check if entity is still valid
                if (entityRef.isValid()) {
                    componentAccessor.removeComponent(
                        entityRef,
                        DynamicLight.getComponentType()
                    );
                }
            });
        }, 3, TimeUnit.SECONDS);
    }

    // =============================================
    // Pulsing Light Effect (CORRECTED - uses Store<EntityStore>)
    // =============================================
    private final Map<Ref<EntityStore>, Integer> pulsingEntities = new ConcurrentHashMap<>();

    public void onTick(float deltaTime, Store<EntityStore> store) {
        for (Map.Entry<Ref<EntityStore>, Integer> entry : pulsingEntities.entrySet()) {
            Ref<EntityStore> entityRef = entry.getKey();
            int tick = entry.getValue() + 1;
            entry.setValue(tick);

            double pulse = Math.sin(tick * 0.1) * 0.5 + 0.5;
            byte radius = (byte) (5 + pulse * 10);

            ColorLight light = new ColorLight(
                radius,
                (byte) 255,
                (byte) (int)(100 + pulse * 100),
                (byte) 50
            );

            DynamicLight dynamicLight = store.getComponent(
                entityRef,
                DynamicLight.getComponentType()
            );

            if (dynamicLight != null) {
                dynamicLight.setColorLight(light);
            }
        }
    }

    public void startPulsingLight(Ref<EntityStore> entityRef) {
        pulsingEntities.put(entityRef, 0);
    }

    public void stopPulsingLight(Ref<EntityStore> entityRef) {
        pulsingEntities.remove(entityRef);
    }
}
