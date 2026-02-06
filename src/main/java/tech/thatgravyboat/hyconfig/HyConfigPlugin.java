package tech.thatgravyboat.hyconfig;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import tech.thatgravyboat.hyconfig.config.PluginConfigs;

import javax.annotation.Nonnull;

public class HyConfigPlugin extends JavaPlugin {

    public HyConfigPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        super.setup();
        PluginConfigs.init();
        this.getCommandRegistry().registerCommand(new HyConfigCommand());
    }
}
