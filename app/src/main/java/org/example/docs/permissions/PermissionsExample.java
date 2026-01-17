package org.example.docs.permissions;

// Example from: hytale-docs/content/permissions/_index.en.md
// Tests the Permissions documentation examples
//
// FINDINGS:
// - HytaleServer.get().getPermissionsModule() does NOT exist - use PermissionsModule.get()
// - PlayerGroupEvent.isAdded() does NOT exist - use PlayerGroupEvent.Added or PlayerGroupEvent.Removed
// - PlayerGroupEvent.getGroup() does NOT exist - use getGroupName()
// - GroupPermissionChangeEvent uses separate classes: Added and Removed
// - PermissionProvider interface does NOT have hasPermission(UUID, String)
// - The interface has: getUserPermissions(), getGroupPermissions(), getGroupsForUser(), etc.

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.permissions.provider.PermissionProvider;
import com.hypixel.hytale.server.core.event.events.permissions.PlayerGroupEvent;
import com.hypixel.hytale.server.core.event.events.permissions.GroupPermissionChangeEvent;
import com.hypixel.hytale.server.core.event.events.permissions.PlayerPermissionChangeEvent;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;

import java.util.Set;
import java.util.UUID;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import javax.annotation.Nonnull;

/**
 * Tests Permissions documentation
 */
public class PermissionsExample extends JavaPlugin {

    public PermissionsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // Register permission events
        registerEvents();
    }

    @Override
    protected void start() {
        // Add custom permission provider
        PermissionsModule permissions = PermissionsModule.get();
        permissions.addProvider(new VIPPermissionProvider());
    }

    // =============================================
    // Accessing Permissions Module - CORRECT
    // Note: HytaleServer.get().getPermissionsModule() does NOT exist!
    // =============================================
    public void accessPermissionsModule() {
        // CORRECT way to access
        PermissionsModule permissions = PermissionsModule.get();

        // WRONG - this method does not exist:
        // PermissionsModule permissions = HytaleServer.get().getPermissionsModule();
    }

    // =============================================
    // Checking Permissions - CORRECT
    // =============================================
    public void checkingPermissions(Player player, CommandContext ctx) {
        PermissionsModule permissions = PermissionsModule.get();
        UUID playerUuid = player.getPlayerRef().getUuid();

        // Check if player has permission
        boolean canEdit = permissions.hasPermission(playerUuid, "hytale.editor.asset");

        // Check with default value
        boolean canBuild = permissions.hasPermission(playerUuid, "myplugin.build", false);

        // Check in command context
        if (permissions.hasPermission(ctx.sender().getUuid(), "myplugin.admin")) {
            // Admin-only logic
        }
    }

    // =============================================
    // User Permissions - CORRECT
    // =============================================
    public void userPermissions(Player player) {
        PermissionsModule permissions = PermissionsModule.get();
        UUID playerUuid = player.getPlayerRef().getUuid();

        // Add permissions
        permissions.addUserPermission(playerUuid, Set.of(
            "myplugin.feature.create",
            "myplugin.feature.delete"
        ));

        // Remove permissions
        permissions.removeUserPermission(playerUuid, Set.of(
            "myplugin.feature.delete"
        ));
    }

    // =============================================
    // Group Permissions - CORRECT
    // =============================================
    public void groupPermissions(Player player) {
        PermissionsModule permissions = PermissionsModule.get();
        UUID playerUuid = player.getPlayerRef().getUuid();

        // Add player to a group
        permissions.addUserToGroup(playerUuid, "moderators");

        // Remove player from a group
        permissions.removeUserFromGroup(playerUuid, "moderators");

        // Get all groups for a player
        Set<String> groups = permissions.getGroupsForUser(playerUuid);

        // Add permissions to a group
        permissions.addGroupPermission("moderators", Set.of(
            "server.kick",
            "server.mute"
        ));

        // Remove permissions from a group
        permissions.removeGroupPermission("moderators", Set.of(
            "server.mute"
        ));
    }

    // =============================================
    // Permission Events - CORRECT
    // Note: Events use subclasses like PlayerGroupEvent.Added
    // =============================================
    public void registerEvents() {
        // Player ADDED to group
        getEventRegistry().register(PlayerGroupEvent.Added.class, event -> {
            UUID playerUuid = event.getPlayerUuid();
            String group = event.getGroupName();  // NOT getGroup()!
            getLogger().at(Level.INFO).log("Player joined group: " + group);
        });

        // Player REMOVED from group
        getEventRegistry().register(PlayerGroupEvent.Removed.class, event -> {
            UUID playerUuid = event.getPlayerUuid();
            String group = event.getGroupName();
            getLogger().at(Level.INFO).log("Player left group: " + group);
        });

        // Group permissions ADDED
        getEventRegistry().register(GroupPermissionChangeEvent.Added.class, event -> {
            String group = event.getGroupName();
            Set<String> added = event.getAddedPermissions();
            getLogger().at(Level.INFO).log("Group " + group + " got permissions: " + added);
        });

        // Group permissions REMOVED
        getEventRegistry().register(GroupPermissionChangeEvent.Removed.class, event -> {
            String group = event.getGroupName();
            Set<String> removed = event.getRemovedPermissions();
            getLogger().at(Level.INFO).log("Group " + group + " lost permissions: " + removed);
        });

        // Player permissions ADDED
        getEventRegistry().register(PlayerPermissionChangeEvent.PermissionsAdded.class, event -> {
            UUID playerUuid = event.getPlayerUuid();
            Set<String> added = event.getAddedPermissions();
            getLogger().at(Level.INFO).log("Player got permissions: " + added);
        });

        // Player permissions REMOVED
        getEventRegistry().register(PlayerPermissionChangeEvent.PermissionsRemoved.class, event -> {
            UUID playerUuid = event.getPlayerUuid();
            Set<String> removed = event.getRemovedPermissions();
            getLogger().at(Level.INFO).log("Player lost permissions: " + removed);
        });
    }

    // =============================================
    // Custom Permission Provider - CORRECT interface
    // Note: PermissionProvider does NOT have hasPermission(UUID, String)!
    // =============================================
    public static class VIPPermissionProvider implements PermissionProvider {
        private final Map<UUID, Set<String>> vipPermissions = new ConcurrentHashMap<>();
        private final Map<UUID, Set<String>> vipGroups = new ConcurrentHashMap<>();

        @Override
        @Nonnull
        public String getName() {
            return "VIPPermissionProvider";
        }

        @Override
        public void addUserPermissions(@Nonnull UUID uuid, @Nonnull Set<String> permissions) {
            vipPermissions.computeIfAbsent(uuid, k -> new HashSet<>()).addAll(permissions);
        }

        @Override
        public void removeUserPermissions(@Nonnull UUID uuid, @Nonnull Set<String> permissions) {
            Set<String> userPerms = vipPermissions.get(uuid);
            if (userPerms != null) {
                userPerms.removeAll(permissions);
            }
        }

        @Override
        public Set<String> getUserPermissions(@Nonnull UUID uuid) {
            return vipPermissions.getOrDefault(uuid, Collections.emptySet());
        }

        @Override
        public void addGroupPermissions(@Nonnull String group, @Nonnull Set<String> permissions) {
            // Not implemented in this example
        }

        @Override
        public void removeGroupPermissions(@Nonnull String group, @Nonnull Set<String> permissions) {
            // Not implemented in this example
        }

        @Override
        public Set<String> getGroupPermissions(@Nonnull String group) {
            return Collections.emptySet();
        }

        @Override
        public void addUserToGroup(@Nonnull UUID uuid, @Nonnull String group) {
            vipGroups.computeIfAbsent(uuid, k -> new HashSet<>()).add(group);
        }

        @Override
        public void removeUserFromGroup(@Nonnull UUID uuid, @Nonnull String group) {
            Set<String> groups = vipGroups.get(uuid);
            if (groups != null) {
                groups.remove(group);
            }
        }

        @Override
        public Set<String> getGroupsForUser(@Nonnull UUID uuid) {
            return vipGroups.getOrDefault(uuid, Collections.emptySet());
        }
    }

    // =============================================
    // Role-Based Access Example - CORRECT
    // =============================================
    public class RoleManager {
        private final PermissionsModule permissions;

        public RoleManager() {
            this.permissions = PermissionsModule.get();
        }

        public void promoteToModerator(UUID playerUuid) {
            permissions.addUserToGroup(playerUuid, "moderators");
            permissions.addUserPermission(playerUuid, Set.of(
                "server.kick",
                "server.mute",
                "server.warn"
            ));
        }

        public void demoteFromModerator(UUID playerUuid) {
            permissions.removeUserFromGroup(playerUuid, "moderators");
            permissions.removeUserPermission(playerUuid, Set.of(
                "server.kick",
                "server.mute",
                "server.warn"
            ));
        }

        public boolean canModerate(UUID playerUuid) {
            return permissions.getGroupsForUser(playerUuid).contains("moderators");
        }
    }

    // =============================================
    // Feature Gating Example - CORRECT
    // =============================================
    public void useFeature(Player player, String featureName) {
        UUID uuid = player.getPlayerRef().getUuid();
        PermissionsModule perms = PermissionsModule.get();

        String permission = "myplugin.feature." + featureName;
        if (!perms.hasPermission(uuid, permission)) {
            player.sendMessage(Message.translation("error.no_permission"));
            return;
        }

        // Execute feature
        executeFeature(player, featureName);
    }

    private void executeFeature(Player player, String featureName) {
        // Feature implementation
    }
}
