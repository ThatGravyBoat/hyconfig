package tech.thatgravyboat.hyconfig.utils;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBinding;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.function.UnaryOperator;

public class ChildUIEventBuilder extends UIEventBuilder {

    private final UIEventBuilder parent;
    private final String selector;
    private final UnaryOperator<EventData> data;

    public ChildUIEventBuilder(UIEventBuilder parent, String selector, UnaryOperator<EventData> data) {
        super();
        this.parent = parent;
        this.selector = selector;
        this.data = data;
    }

    private EventData update(@Nullable EventData data) {
        if (data == null) {
            return this.data.apply(null);
        }
        var events = new HashMap<>(data.events());
        for (var entry : events.entrySet()) {
            if (entry.getKey().startsWith("@")) {
                events.put(entry.getKey(), this.selector + " " + entry.getValue());
            }
        }
        return this.data.apply(new EventData(events));
    }

    @Nonnull
    @Override
    public UIEventBuilder addEventBinding(CustomUIEventBindingType type, String selector) {
        return this.addEventBinding(type, selector, null, true);
    }

    @Nonnull
    @Override
    public UIEventBuilder addEventBinding(CustomUIEventBindingType type, String selector, boolean locksInterface) {
        return this.addEventBinding(type, selector, null, locksInterface);
    }

    @Nonnull
    @Override
    public UIEventBuilder addEventBinding(CustomUIEventBindingType type, String selector, EventData data) {
        return this.addEventBinding(type, selector, data, true);
    }

    @Nonnull
    @Override
    public UIEventBuilder addEventBinding(CustomUIEventBindingType type, String selector, @Nullable EventData data, boolean locksInterface) {
        return this.parent.addEventBinding(
                type,
                (this.selector + " " + selector).trim(),
                this.update(data),
                locksInterface
        );
    }

    @Nonnull
    @Override
    public CustomUIEventBinding[] getEvents() {
        return this.parent.getEvents();
    }
}
