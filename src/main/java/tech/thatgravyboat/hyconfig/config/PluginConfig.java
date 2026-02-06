package tech.thatgravyboat.hyconfig.config;

import com.hypixel.hytale.function.supplier.SupplierUtil;
import com.hypixel.hytale.server.core.util.Config;
import tech.thatgravyboat.hyconfig.elements.ConfigElement;
import tech.thatgravyboat.hyconfig.elements.ConfigEntryInfo;
import tech.thatgravyboat.hyconfig.utils.ReflectionUtils;

import java.util.LinkedHashMap;
import java.util.Map;

public class PluginConfig {

    private final Config<?> config;
    private final String name;
    private final boolean internal;
    private final Map<String, ConfigElement> elements = new LinkedHashMap<>();

    PluginConfig(Config<?> config, String name, boolean internal) {
        this.config = config;
        this.name = name;
        this.internal = internal;

        var data = SupplierUtil.cache(() -> {
            try {
                return config.get();
            } catch (IllegalStateException e) {
                return config.load().join();
            }
        });
        var codec = ReflectionUtils.getCodec(config);
        var entries = ReflectionUtils.getEntries(codec);

        for (var entry : entries.entrySet()) {
            var value = entry.getValue();
            if (value.size() != 1) continue;

            var key = entry.getKey();
            var field = value.getFirst();
            var info = ConfigEntryInfo.of(key, field);
            if (info == null) continue;

            var id = generateId();
            var element = ConfigElement.fromCodecUnchecked(data, info, field);
            if (element == null) continue;
            elements.put(id, element);
        }
    }

    public void save() {
        config.save().join();
    }

    public Map<String, ConfigElement> elements() {
        return elements;
    }

    public String name() {
        return name;
    }

    public boolean isInternal() {
        return internal;
    }

    public boolean matches(String query) {
        for (var element : elements.values()) {
            if (element.info().matches(query)) {
                return true;
            }
        }
        return this.name.toLowerCase().contains(query.toLowerCase());
    }

    private static String generateId() {
        var builder = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            builder.append((char) ('a' + (int) (Math.random() * 26)));
        }
        return builder.toString();
    }
}
