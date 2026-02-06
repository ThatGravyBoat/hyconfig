package tech.thatgravyboat.hyconfig.elements;

import com.google.gson.JsonObject;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderField;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import tech.thatgravyboat.hyconfig.utils.ReflectionUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;

import javax.annotation.Nonnull;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public record BooleanConfigElement(
        ConfigEntryInfo info, BooleanSupplier getter, BooleanConsumer setter
) implements ConfigElement {

    public static <T> BooleanConfigElement of(Supplier<T> instance, ConfigEntryInfo key, BuilderField<T, Boolean> field) {
        var getter = ReflectionUtils.getGetter(field);
        var setter = ReflectionUtils.getSetter(field);
        var info = new ExtraInfo();
        return new BooleanConfigElement(
                key,
                () -> getter.apply(instance.get(), info),
                value -> setter.accept(instance.get(), value, info)
        );
    }

    @Override
    public void build(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events) {
        ui.append("HyConfig/Elements/Boolean.ui");
        ui.set("#Component.Value", this.getter.getAsBoolean());
        ui.set("#Title.Text", this.info.key());
        if (this.info.documentation() != null) ui.set("#Title.TooltipText", this.info.documentation());

        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#Component", false);
    }

    @Override
    public void handle(JsonObject data) {
        this.setter.accept(!this.getter.getAsBoolean());
    }
}
