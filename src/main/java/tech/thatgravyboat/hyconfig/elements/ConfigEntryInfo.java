package tech.thatgravyboat.hyconfig.elements;

import com.hypixel.hytale.codec.builder.BuilderField;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.validator.RangeValidator;
import tech.thatgravyboat.hyconfig.utils.ReflectionUtils;

import java.util.function.Function;

public record ConfigEntryInfo(
        String key,
        String documentation,

        Number min,
        Number max
) {

    public static ConfigEntryInfo of(String key, BuilderField<?, ?> field) {
        var validators = field.getValidators();
        if (validators != null && !validators.isEmpty()) {
            if (validators.size() != 1) return null;
            var validator = validators.getFirst();
            var min = getValue(validator, ReflectionUtils::getMin);
            var max = getValue(validator, ReflectionUtils::getMax);

            return new ConfigEntryInfo(key, field.getDocumentation(), min, max);
        }
        return new ConfigEntryInfo(key, field.getDocumentation(), null, null);
    }

    private static Number getValue(Validator<?> validator, Function<RangeValidator<?>, Comparable<?>> getter) {
        if (validator instanceof RangeValidator<?> range && getter.apply(range) instanceof Number number) {
            return number;
        }
        return null;
    }

    public ConfigEntryInfo withRangeIfNull(Number min, Number max) {
        return new ConfigEntryInfo(this.key, this.documentation, this.min != null ? this.min : min, this.max != null ? this.max : max);
    }

    public boolean matches(String query) {
        return this.key.toLowerCase().contains(query.toLowerCase())
                || (this.documentation != null && this.documentation.toLowerCase().contains(query.toLowerCase()));
    }
}
