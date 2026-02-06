package tech.thatgravyboat.hyconfig.pages;

import com.google.gson.JsonObject;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.hyconfig.config.PluginConfig;
import tech.thatgravyboat.hyconfig.config.PluginConfigs;

import javax.annotation.Nonnull;
import java.util.List;

public class ConfigsPage extends HyConfigPage {

    private List<PluginConfig> configs = List.of();
    private String search = "";
    private boolean showInternal = false;

    public ConfigsPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismissOrCloseThroughInteraction);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        ui.append("HyConfig/ConfigsPage.ui");

        this.updateContent(ui, events);

        events.addEventBinding(CustomUIEventBindingType.Activating, "#CloseButton", EventData.of("action", "close"));
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#Filter", EventData.of("action", "filter"));
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#SearchInput", new EventData()
                .append("action", "search")
                .append("@Query", "#SearchInput.Value"), false
        );
    }

    public void updateContent(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events) {
        ui.clear("#Content");
        setScrollbar("#Content", ui);

        this.configs = PluginConfigs.configs()
                .stream()
                .filter(config -> !config.elements().isEmpty())
                .filter(config -> {
                    if (this.showInternal || !config.isInternal()) {
                        return this.search.isEmpty() || config.matches(this.search);
                    }
                    return !this.search.isEmpty() && config.matches(this.search);
                })
                .toList();

        int line = 0;
        for (var config : this.configs) {
            ui.append("#Content", config.isInternal() ? "HyConfig/Buttons/ConfigsButtonInternal.ui" : "HyConfig/Buttons/ConfigsButton.ui");
            ui.set("#Content[%d].Text".formatted(line), config.name());

            events.addEventBinding(
                    CustomUIEventBindingType.Activating,
                    "#Content[%d]".formatted(line),
                    EventData.of("index", String.valueOf(line)).append("action", "open"),
                    false
            );

            line++;
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, JsonObject json) {
        var action = json.get("action").getAsString();
        switch (action) {
            case "close" -> this.close();
            case "search" -> {
                this.search = json.get("@Query").getAsString();
                this.update(this::updateContent);
            }
            case "filter" -> {
                this.showInternal = !this.showInternal;
                this.update(this::updateContent);
            }
            case "open" -> {
                var index = Integer.parseInt(json.get("index").getAsString());
                var config = this.configs.get(index);

                var player = store.getComponent(ref, Player.getComponentType());
                var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                if (player == null || playerRef == null) return;

                player.getPageManager().openCustomPage(ref, store, new ConfigPage(playerRef, config));
            }
            default -> this.rebuild();
        }
    }
}
