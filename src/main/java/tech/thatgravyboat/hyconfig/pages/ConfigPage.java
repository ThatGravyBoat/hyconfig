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
import tech.thatgravyboat.hyconfig.utils.ChildUICommandBuilder;
import tech.thatgravyboat.hyconfig.utils.ChildUIEventBuilder;

import javax.annotation.Nonnull;

public class ConfigPage extends HyConfigPage {

    private final PluginConfig config;
    private String search = "";
    private boolean hasUnsavedChanges = false;

    public ConfigPage(@Nonnull PlayerRef playerRef, PluginConfig config) {
        super(playerRef, CustomPageLifetime.CanDismissOrCloseThroughInteraction);
        this.config = config;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        ui.append("HyConfig/ConfigPage.ui");
        ui.set("#Title #TitleText.Text", this.config.name());

        this.updateContent(ui, events);

        events.addEventBinding(CustomUIEventBindingType.Activating, "#BackButton", EventData.of("action", "back"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#CloseButton", EventData.of("action", "close"));
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#SearchInput", new EventData()
                .append("action", "search")
                .append("@Query", "#SearchInput.Value"), false
        );
    }

    public void updateContent(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events) {
        ui.clear("#Content");
        setScrollbar("#Content", ui);

        for (var entry : this.config.elements().entrySet()) {
            var id = entry.getKey();
            var value = entry.getValue();
            if (!this.search.isEmpty() && !value.info().matches(this.search)) continue;

            ui.appendInline(
                    "#Content",
                    "Group #%s {  }".formatted(id)
            );

            var childUi = new ChildUICommandBuilder(ui, "#Content #%s".formatted(id));
            var childEvents = new ChildUIEventBuilder(events, "#Content #%s".formatted(id), data -> {
                data = data == null ? new EventData() : new EventData(data.events());
                return data.append("element", id).append("action", "config");
            });
            value.build(childUi, childEvents);
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, JsonObject json) {
        var action = json.get("action").getAsString();
        switch (action) {
            case "back" -> {
                var player = store.getComponent(ref, Player.getComponentType());
                if (player != null) {
                    player.getPageManager().openCustomPage(ref, store, new ConfigsPage(playerRef));
                }
            }
            case "close" -> this.close();
            case "search" -> {
                this.search = json.get("@Query").getAsString().toLowerCase();
                this.update(this::updateContent);
            }
            case "config" -> {
                this.hasUnsavedChanges = true;

                var elementId = json.get("element").getAsString();
                var element = this.config.elements().get(elementId);
                if (element != null) {
                    element.handle(json);
                }
            }
            default -> this.rebuild();
        }
    }

    @Override
    public void onDismiss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        super.onDismiss(ref, store);
        if (this.hasUnsavedChanges) {
            this.config.save();
        }
    }
}
