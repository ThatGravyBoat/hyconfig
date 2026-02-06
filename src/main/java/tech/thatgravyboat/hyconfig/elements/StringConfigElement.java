package tech.thatgravyboat.hyconfig.elements;

import com.google.gson.JsonObject;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderField;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import tech.thatgravyboat.hyconfig.utils.ReflectionUtils;

import javax.annotation.Nonnull;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record StringConfigElement(
        ConfigEntryInfo info,
        Supplier<String> getter, Consumer<String> setter
) implements ConfigElement {

    public static <T> StringConfigElement of(Supplier<T> instance, ConfigEntryInfo key, BuilderField<T, String> field) {
        var getter = ReflectionUtils.getGetter(field);
        var setter = ReflectionUtils.getSetter(field);
        var info = new ExtraInfo();
        return new StringConfigElement(
                key,
                () -> getter.apply(instance.get(), info),
                value -> setter.accept(instance.get(), value, info)
        );
    }

    @Override
    public void build(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events) {
        var value = this.getter.get();

        ui.append("HyConfig/Elements/String.ui");
        ui.set("#Component.Value", value != null ? value : "");
        ui.set("#Component.IsReadOnly", value == null);
        ui.set("#Title.Text", this.info.key());
        if (this.info.documentation() != null) ui.set("#Title.TooltipText", this.info.documentation());

        events.addEventBinding(
                CustomUIEventBindingType.ValueChanged,
                "#Component",
                new EventData()
                        .append("@Value", "#Component.Value")
                        .append("ReadOnly", Boolean.toString(value == null)),
                false
        );
    }

    @Override
    public void handle(JsonObject data) {
        if (data.get("ReadOnly").getAsBoolean()) return;
        this.setter.accept(data.get("@Value").getAsString());
    }
}
