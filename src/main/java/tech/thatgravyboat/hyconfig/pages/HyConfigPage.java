package tech.thatgravyboat.hyconfig.pages;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomPage;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.ui.PatchStyle;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.function.BiConsumer;

public abstract class HyConfigPage extends CustomUIPage {

    private static final HytaleLogger LOGGER = HytaleLogger.get("HyConfigPage");

    public HyConfigPage(@Nonnull PlayerRef ref, @Nonnull CustomPageLifetime lifetime) {
        super(ref, lifetime);
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, String rawData) {
        try {
            var json = JsonParser.parseString(rawData).getAsJsonObject();
            this.handleDataEvent(ref, store, json);
        } catch (Exception e) {
            LOGGER.atSevere().withCause(e).log("Error handling data event in %s", this.getClass().getName());
            this.close();
        }
    }

    public abstract void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, JsonObject json);

    public void setScrollbar(String selector, UICommandBuilder ui) {
        ui.set("%s.LayoutMode".formatted(selector), "TopScrolling");
        ui.set("%s.ScrollbarStyle.Spacing".formatted(selector), 6);
        ui.set("%s.ScrollbarStyle.Size".formatted(selector), 6);
        ui.setObject("%s.ScrollbarStyle.Background".formatted(selector), patch("Common/Scrollbar.png", 3));
        ui.setObject("%s.ScrollbarStyle.Handle".formatted(selector), patch("Common/ScrollbarHandle.png", 3));
        ui.setObject("%s.ScrollbarStyle.HoveredHandle".formatted(selector), patch("Common/ScrollbarHandleHovered.png", 3));
        ui.setObject("%s.ScrollbarStyle.DraggedHandle".formatted(selector), patch("Common/ScrollbarHandleDragged.png", 3));
    }

    private static PatchStyle patch(String path, int border) {
        return new PatchStyle().setTexturePath(Value.of(path)).setBorder(Value.of(border));
    }

    public void update(BiConsumer<UICommandBuilder, UIEventBuilder> updater) {
        var ui = new UICommandBuilder();
        var events = new UIEventBuilder();
        var ref = this.playerRef.getReference();
        if (ref == null) return;
        var store = ref.getStore();
        var player = store.getComponent(ref, Player.getComponentType());
        if (player == null) return;

        updater.accept(ui, events);
        player.getPageManager().updateCustomPage(new CustomPage(this.getClass().getName(), false, false, this.lifetime, ui.getCommands(), events.getEvents()));
    }

}
