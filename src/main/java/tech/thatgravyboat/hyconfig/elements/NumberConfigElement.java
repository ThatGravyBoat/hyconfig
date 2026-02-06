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
import java.util.function.Function;
import java.util.function.Supplier;

public record NumberConfigElement<T extends Number>(
        ConfigEntryInfo info,
        Supplier<T> getter, Consumer<T> setter, Function<Number, T> parser
) implements ConfigElement {

    public static <I> NumberConfigElement<Byte> ofByte(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Byte> field) {
        info = info.withRangeIfNull(Byte.MIN_VALUE, Byte.MAX_VALUE);
        return of(instance, info, field, Number::byteValue);
    }

    public static <I> NumberConfigElement<Short> ofShort(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Short> field) {
        info = info.withRangeIfNull(Short.MIN_VALUE, Short.MAX_VALUE);
        return of(instance, info, field, Number::shortValue);
    }

    public static <I> NumberConfigElement<Integer> ofInteger(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Integer> field) {
        info = info.withRangeIfNull(Integer.MIN_VALUE, Integer.MAX_VALUE);
        return of(instance, info, field, Number::intValue);
    }

    public static <I> NumberConfigElement<Long> ofLong(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Long> field) {
        info = info.withRangeIfNull(Long.MIN_VALUE, Long.MAX_VALUE);
        return of(instance, info, field, Number::longValue);
    }

    public static <I> NumberConfigElement<Float> ofFloat(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Float> field) {
        info = info.withRangeIfNull(Float.MIN_VALUE, Float.MAX_VALUE);
        return of(instance, info, field, Number::floatValue);
    }

    public static <I> NumberConfigElement<Double> ofDouble(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, Double> field) {
        info = info.withRangeIfNull(Double.MIN_VALUE, Double.MAX_VALUE);
        return of(instance, info, field, Number::doubleValue);
    }

    private static <I, T extends Number> NumberConfigElement<T> of(Supplier<I> instance, ConfigEntryInfo info, BuilderField<I, T> field, Function<Number, T> parser) {
        var getter = ReflectionUtils.getGetter(field);
        var setter = ReflectionUtils.getSetter(field);
        var codecInfo = new ExtraInfo();
        return new NumberConfigElement<>(
                info,
                () -> getter.apply(instance.get(), codecInfo),
                value -> setter.accept(instance.get(), value, codecInfo),
                parser
        );
    }

    @Override
    public void build(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events) {
        var value = this.getter.get();
        var min = this.info.min().doubleValue();
        var max = this.info.max().doubleValue();
        var fallback = max >= 0 && min <= 0 ? 0 : min;
        var isBound = value != null;

        ui.append("HyConfig/Elements/Number.ui");
        ui.set("#Title.Text", this.info.key());
        if (this.info.documentation() != null) ui.set("#Title.TooltipText", this.info.documentation());

        if (min != Double.MIN_VALUE && min != Float.MIN_VALUE) ui.set("#Component.Format.MinValue", min);
        if (max != Double.MAX_VALUE && max != Float.MAX_VALUE) ui.set("#Component.Format.MaxValue", max);
        ui.set("#Component.Format.MaxDecimalPlaces", value instanceof Float || value instanceof Double ? 3 : 0);
        ui.set("#Component.IsReadOnly", !isBound);
        ui.set("#Component.Value", isBound ? value.doubleValue() : fallback);

        events.addEventBinding(
                CustomUIEventBindingType.ValueChanged,
                "#Component",
                new EventData()
                        .append("@Value", "#Component.Value")
                        .append("ReadOnly", Boolean.toString(!isBound)),
                false
        );
    }

    @Override
    public void handle(JsonObject data) {
        if (data.get("ReadOnly").getAsBoolean()) return;
        var value = Double.parseDouble(data.get("@Value").getAsString());
        this.setter.accept(this.parser.apply(value));
    }
}
