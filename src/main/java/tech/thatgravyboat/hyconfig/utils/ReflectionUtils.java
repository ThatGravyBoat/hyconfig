package tech.thatgravyboat.hyconfig.utils;

import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.builder.BuilderField;
import com.hypixel.hytale.codec.validation.validator.RangeValidator;
import com.hypixel.hytale.function.consumer.TriConsumer;
import com.hypixel.hytale.server.core.plugin.PluginBase;
import com.hypixel.hytale.server.core.util.Config;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@SuppressWarnings("unchecked")
public class ReflectionUtils {

    private static final Field CODEC_FIELD = getField(Config.class, "codec", BuilderCodec.class);
    private static final Field NAME_FIELD = getField(Config.class, "name", String.class);
    private static final Field CONFIGS_FIELD = getField(PluginBase.class, "configs", List.class);
    private static final Field ENTRIES_FIELD = getField(BuilderCodec.class, "entries", Map.class);
    private static final Field GETTER_FIELD = getField(BuilderField.class, "getter", BiFunction.class);
    private static final Field SETTER_FIELD = getField(BuilderField.class, "setter", TriConsumer.class);
    private static final Field MIN_FIELD = getField(RangeValidator.class, "min", Comparable.class);
    private static final Field MAX_FIELD = getField(RangeValidator.class, "max", Comparable.class);

    public static <T> BuilderCodec<T> getCodec(Config<T> config) {
        return getFieldValue(config, CODEC_FIELD, BuilderCodec.class);
    }

    public static String getName(Config<?> config) {
        return getFieldValue(config, NAME_FIELD, String.class);
    }

    public static Map<String, List<BuilderField<?, ?>>> getEntries(BuilderCodec<?> codec) {
        return (Map<String, List<BuilderField<?, ?>>>) getFieldValue(codec, ENTRIES_FIELD, Map.class);
    }

    public static <Type, FieldType> BiFunction<Type, ExtraInfo, FieldType> getGetter(BuilderField<Type, FieldType> field) {
        return getFieldValue(field, GETTER_FIELD, BiFunction.class);
    }

    public static <Type, FieldType> TriConsumer<Type, FieldType, ExtraInfo> getSetter(BuilderField<Type, FieldType> field) {
        return getFieldValue(field, SETTER_FIELD, TriConsumer.class);
    }

    public static List<Config<?>> getConfigs(PluginBase plugin) {
        if (CONFIGS_FIELD != null) {
            try {
                var configs = (List<?>) CONFIGS_FIELD.get(plugin);
                if (configs.isEmpty()) return List.of();
                if (!(configs.getFirst() instanceof Config<?>)) return List.of();
                return (List<Config<?>>) configs;
            } catch (Throwable _) {
            }
        }
        return List.of();
    }

    public static <T extends Comparable<T>> T getMin(RangeValidator<T> validator) {
        return (T) getFieldValue(validator, MIN_FIELD, Comparable.class);
    }

    public static <T extends Comparable<T>> T getMax(RangeValidator<T> validator) {
        return (T) getFieldValue(validator, MAX_FIELD, Comparable.class);
    }

    private static <T> T getFieldValue(Object instance, Field field, Class<T> type) {
        try {
            Object value = field.get(instance);
            if (type.isInstance(value)) {
                return type.cast(value);
            }
        } catch (Throwable _) {
        }
        return null;
    }

    private static Field getField(Class<?> clazz, String fieldName, Class<?> fieldType) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            if (field.getType() != fieldType) throw new IllegalStateException("Unexpected field type for " + fieldName);
            return field;
        } catch (Throwable e) {
            return null;
        }
    }
}
