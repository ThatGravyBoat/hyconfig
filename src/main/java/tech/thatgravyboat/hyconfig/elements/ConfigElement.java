package tech.thatgravyboat.hyconfig.elements;

import com.google.gson.JsonObject;
import com.hypixel.hytale.codec.builder.BuilderField;
import com.hypixel.hytale.codec.codecs.simple.*;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

public interface ConfigElement {

    ConfigEntryInfo info();

    void build(@Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events);

    void handle(JsonObject data);

    @SuppressWarnings("unchecked")
    static <T> ConfigElement fromCodecUnchecked(Supplier<?> data, ConfigEntryInfo info, BuilderField<?, ?> field) {
        return fromCodec((Supplier<T>) data, info, (BuilderField<T, ?>) field);
    }

    @SuppressWarnings("unchecked")
    static <T> ConfigElement fromCodec(Supplier<T> data, ConfigEntryInfo info, BuilderField<T, ?> field) {
        var fieldCodec = field.getCodec();
        var codec = fieldCodec.getChildCodec();

        return switch (codec) {
            case BooleanCodec _ -> BooleanConfigElement.of(data, info, ((BuilderField<T, Boolean>) field));
            case ByteCodec _ -> NumberConfigElement.ofByte(data, info, ((BuilderField<T, Byte>) field));
            case ShortCodec _ -> NumberConfigElement.ofShort(data, info, ((BuilderField<T, Short>) field));
            case IntegerCodec _ -> NumberConfigElement.ofInteger(data, info, ((BuilderField<T, Integer>) field));
            case LongCodec _ -> NumberConfigElement.ofLong(data, info, ((BuilderField<T, Long>) field));
            case FloatCodec _ -> NumberConfigElement.ofFloat(data, info, ((BuilderField<T, Float>) field));
            case DoubleCodec _ -> NumberConfigElement.ofDouble(data, info, ((BuilderField<T, Double>) field));
            case StringCodec _ -> StringConfigElement.of(data, info, ((BuilderField<T, String>) field));
            default -> null;
        };
    }
}
