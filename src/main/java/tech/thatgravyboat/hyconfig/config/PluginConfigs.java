package tech.thatgravyboat.hyconfig.config;

import com.hypixel.hytale.server.core.plugin.PluginManager;
import tech.thatgravyboat.hyconfig.utils.ReflectionUtils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PluginConfigs {

    private static final List<PluginConfig> CONFIGS = new CopyOnWriteArrayList<>();

    public static void init() {
        for (var plugin : PluginManager.get().getPlugins()) {
            var id = plugin.getIdentifier();
            var configs = ReflectionUtils.getConfigs(plugin);

            for (var config : configs) {
                var name = ReflectionUtils.getName(config);
                if (name.equals("config") || configs.size() == 1) {
                    name = id.getName();
                } else if (!id.getName().equalsIgnoreCase(name)) {
                    name = id.getName() + " " + name;
                }

                CONFIGS.add(new PluginConfig(config, name, id.getGroup().equals("Hytale")));
            }
        }
    }

    public static List<PluginConfig> configs() {
        return CONFIGS;
    }
}
