package external.injection.config.foavin.provider;


import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;

import java.util.function.Supplier;

public interface ConfigProvider {

    String getRaw(String property);

    default void onChange() {}

    default String resolveRaw(String key, String defaultValue, boolean errorIfNotFound) {
        String result = getRaw(key);
        if ((result == null || result.isBlank()) && defaultValue != null && !defaultValue.isEmpty()) {
            result = defaultValue;
        }
        if (result == null || result.isBlank()) {
            if (errorIfNotFound) {
                throw new ConfigNotFoundException(key);
            } else {
                return null;
            }
        } else {
            return result;
        }
    }

    default String resolveString(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveRaw(property, defaultValue, errorIfNotFound);
    }

    default ConfigValue<String> resolveStringConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveString(property, defaultValue, errorIfNotFound));
    }

    default Boolean resolveBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Boolean.parseBoolean(tmp) : null;
    }

    default ConfigValue<Boolean> resolveBooleanConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveBoolean(property, defaultValue, errorIfNotFound));
    }

    default Character resolveCharacter(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp.charAt(0) : null;
    }

    default ConfigValue<Character> resolveCharacterConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveCharacter(property, defaultValue, errorIfNotFound));
    }

    default Byte resolveByte(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Byte.parseByte(tmp) : null;
    }

    default ConfigValue<Byte> resolveByteConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveByte(property, defaultValue, errorIfNotFound));
    }

    default Short resolveShort(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Short.parseShort(tmp) : null;
    }

    default ConfigValue<Short> resolveShortConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveShort(property, defaultValue, errorIfNotFound));
    }

    default Integer resolveInteger(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Integer.parseInt(tmp) : null;
    }

    default ConfigValue<Integer> resolveIntegerConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveInteger(property, defaultValue, errorIfNotFound));
    }

    default Long resolveLong(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Long.parseLong(tmp) : null;
    }

    default ConfigValue<Long> resolveLongConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveLong(property, defaultValue, errorIfNotFound));
    }

    default Float resolveFloat(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Float.parseFloat(tmp) : null;
    }

    default ConfigValue<Float> resolveFloatConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveFloat(property, defaultValue, errorIfNotFound));
    }

    default Double resolveDouble(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Double.parseDouble(tmp) : null;
    }

    default ConfigValue<Double> resolveDoubleConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue.ImplSupplier<>(() -> resolveDouble(property, defaultValue, errorIfNotFound));
    }

}