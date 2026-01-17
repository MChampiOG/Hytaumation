package org.example.docs.effects;

// Example from: hytale-docs/content/effects/entity-effects.en.md
// Tests the Entity Effects documentation examples
//
// FINDINGS (DOCUMENTED CODE HAS ISSUES):
// - OverlapBehavior is at com.hypixel.hytale.server.core.asset.type.entityeffect.config.OverlapBehavior
// - BuffCommand.execute() returns void, should return CompletableFuture<Void>
// - ctx.getArg("name", Type.class) does NOT exist - use requiredArg.get(ctx)
// - target.getPlayer() does NOT exist - PlayerRef doesn't have this method
// - ctx.getSender() should be ctx.sender()
// - target.getName() should be target.getUsername()
// - player.sendMessage("text") should use Message.raw("text")
// - player.getEntityRef() does NOT exist - use player.getReference()
// - store.getComponent() requires Store<EntityStore>, not EntityStore

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.OverlapBehavior;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.RemovalBehavior;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;

import java.util.concurrent.CompletableFuture;

/**
 * Tests Entity Effects documentation examples
 */
public class EntityEffectsExample extends JavaPlugin {

    public EntityEffectsExample(JavaPluginInit init) {
        super(init);
    }

    // =============================================
    // Accessing Effect Assets (DOCUMENTED - CORRECT)
    // =============================================
    public void accessEffectAssets() {
        // Get effect by ID
        EntityEffect effect = EntityEffect.getAssetMap().getAsset("fire_resistance");

        // Get effect index for operations
        if (effect != null) {
            int effectIndex = EntityEffect.getAssetMap().getIndex(effect.getId());
        }
    }

    // =============================================
    // EffectControllerComponent - Getting controller
    // CORRECTED: Uses Store<EntityStore> instead of EntityStore
    // =============================================
    public void getEffectController(Ref<EntityStore> entityRef, Store<EntityStore> store) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );
    }

    // =============================================
    // Adding Effects - Basic Addition (CORRECTED)
    // =============================================
    public void addBasicEffect(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        EntityEffect effect = EntityEffect.getAssetMap().getAsset("speed_boost");

        if (controller != null && effect != null) {
            controller.addEffect(
                entityRef,
                effect,
                componentAccessor
            );
        }
    }

    // =============================================
    // Adding Effects - With Custom Duration (CORRECTED)
    // =============================================
    public void addEffectWithDuration(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        EntityEffect effect = EntityEffect.getAssetMap().getAsset("speed_boost");

        if (controller != null && effect != null) {
            controller.addEffect(
                entityRef,
                effect,
                100.0f,                      // Duration in seconds
                OverlapBehavior.EXTEND,      // How to handle overlap
                componentAccessor
            );
        }
    }

    // =============================================
    // Adding Effects - Infinite Effects (CORRECTED)
    // =============================================
    public void addInfiniteEffect(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        EntityEffect effect = EntityEffect.getAssetMap().getAsset("permanent_buff");

        if (controller != null && effect != null) {
            controller.addInfiniteEffect(
                entityRef,
                EntityEffect.getAssetMap().getIndex(effect.getId()),
                effect,
                componentAccessor
            );
        }
    }

    // =============================================
    // Removing Effects (CORRECTED)
    // =============================================
    public void removeEffect(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        EntityEffect effect = EntityEffect.getAssetMap().getAsset("speed_boost");

        if (controller != null && effect != null) {
            controller.removeEffect(
                entityRef,
                EntityEffect.getAssetMap().getIndex(effect.getId()),
                componentAccessor
            );
        }
    }

    // =============================================
    // Overlap Behaviors Usage (CORRECTED)
    // =============================================
    public void overlapBehaviorExamples(Ref<EntityStore> entityRef, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        EntityEffect effect = EntityEffect.getAssetMap().getAsset("buff");

        if (controller != null && effect != null) {
            // Extend duration if already applied
            controller.addEffect(entityRef, effect, 30.0f, OverlapBehavior.EXTEND, componentAccessor);

            // Replace with fresh duration
            controller.addEffect(entityRef, effect, 30.0f, OverlapBehavior.OVERWRITE, componentAccessor);

            // Only apply if not already active
            controller.addEffect(entityRef, effect, 30.0f, OverlapBehavior.IGNORE, componentAccessor);
        }
    }

    // =============================================
    // Buff Command - CORRECTED VERSION
    // Fixed: return type, argument API, sender API, PlayerRef API
    // =============================================
    public static class BuffCommandCorrected extends AbstractCommand {
        private final RequiredArg<PlayerRef> playerArg;
        private final RequiredArg<String> effectArg;
        private final RequiredArg<Integer> durationArg;

        // Would be injected during plugin init
        private Store<EntityStore> store;
        private ComponentAccessor<EntityStore> componentAccessor;

        public BuffCommandCorrected() {
            super("buff", "effects.command.buff.description");
            this.playerArg = withRequiredArg("player", "Target player", ArgTypes.PLAYER_REF);
            this.effectArg = withRequiredArg("effect", "Effect ID", ArgTypes.STRING);
            this.durationArg = withRequiredArg("duration", "Duration in seconds", ArgTypes.INTEGER);
        }

        @Override
        protected CompletableFuture<Void> execute(CommandContext ctx) {
            PlayerRef target = playerArg.get(ctx);
            String effectId = effectArg.get(ctx);
            int duration = durationArg.get(ctx);

            // CORRECTED: Use target.getReference() - PlayerRef doesn't have getPlayer()
            Ref<EntityStore> entityRef = target.getReference();
            if (entityRef == null || !entityRef.isValid()) {
                ctx.sender().sendMessage(Message.raw("Player not found"));
                return null;
            }

            EntityEffect effect = EntityEffect.getAssetMap().getAsset(effectId);
            if (effect == null) {
                ctx.sender().sendMessage(Message.raw("Unknown effect: " + effectId));
                return null;
            }

            EffectControllerComponent controller = store.getComponent(
                entityRef,
                EffectControllerComponent.getComponentType()
            );

            if (controller != null) {
                controller.addEffect(
                    entityRef,
                    effect,
                    (float) duration,
                    OverlapBehavior.EXTEND,
                    componentAccessor
                );
            }

            // CORRECTED: target.getUsername() instead of target.getName()
            ctx.sender().sendMessage(Message.raw("Applied " + effectId + " to " + target.getUsername()));
            return null;
        }
    }

    // =============================================
    // Damage Over Time Effect - CORRECTED
    // Uses player.getReference() and Message.raw()
    // =============================================
    public void applyPoison(Player player, float duration, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EntityEffect poison = EntityEffect.getAssetMap().getAsset("poison");

        // CORRECTED: Use player.getReference() instead of player.getEntityRef()
        Ref<EntityStore> entityRef = player.getReference();
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        if (controller != null && poison != null) {
            controller.addEffect(
                entityRef,
                poison,
                duration,
                OverlapBehavior.EXTEND,
                componentAccessor
            );
        }

        // CORRECTED: Use Message.raw()
        player.getPlayerRef().sendMessage(Message.raw("You have been poisoned!"));
    }

    // =============================================
    // Clear All Effects - CORRECTED
    // =============================================
    public void clearAllEffects(Player player, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        Ref<EntityStore> entityRef = player.getReference();
        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        if (controller != null) {
            controller.clearEffects(
                entityRef,
                componentAccessor
            );
        }

        // CORRECTED: Use Message.raw()
        player.getPlayerRef().sendMessage(Message.raw("All effects cleared!"));
    }

    // =============================================
    // Combining with Other Effects - CORRECTED
    // player.getPosition() does NOT exist on Player
    // =============================================
    public void applyMagicBuff(Player player, Store<EntityStore> store, ComponentAccessor<EntityStore> componentAccessor) {
        EntityEffect buff = EntityEffect.getAssetMap().getAsset("magic_power");
        Ref<EntityStore> entityRef = player.getReference();

        EffectControllerComponent controller = store.getComponent(
            entityRef,
            EffectControllerComponent.getComponentType()
        );

        if (controller != null && buff != null) {
            controller.addEffect(entityRef, buff, componentAccessor);
        }

        // Add visual glow
        ColorLight glow = new ColorLight((byte) 10, (byte) 200, (byte) 50, (byte) 255);
        DynamicLight light = new DynamicLight(glow);
        componentAccessor.putComponent(
            entityRef,
            DynamicLight.getComponentType(),
            light
        );

        // NOTE: player.getPosition() does NOT exist
        // Would need to get position from TransformComponent via the entity store
    }
}
