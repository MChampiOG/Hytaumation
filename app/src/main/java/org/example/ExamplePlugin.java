package org.example;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;

/**
 * Main example plugin.
 * Individual documentation examples are in org.example.docs package.
 */
public class ExamplePlugin extends JavaPlugin {
    private Config<MyConfig> config;

    public ExamplePlugin(JavaPluginInit init) {
        super(init);
	config = withConfig(MyConfig.CODEC);
    }

    @Override
    public void setup() {

    }

    @Override
    public void start() {
        // Register commands from documentation examples
        getCommandRegistry().registerCommand(new org.example.docs.commands.CreatingCommandsExample.HelloCommand());
    }

    @Override
    public void shutdown() {
    }
}
