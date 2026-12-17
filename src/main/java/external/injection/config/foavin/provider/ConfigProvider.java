package external.injection.config.foavin.provider;


import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;

import java.util.function.Supplier;

public interface ConfigProvider {

    String getRaw(String property);

    default boolean isErrorOnResolve() {
        return true;
    }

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

    default <T> ConfigValue<T> resolveConfigValueOrError(Supplier<ConfigValue<T>> resolveConfigValue) {
        try {
            return resolveConfigValue.get();
        } catch (ConfigNotFoundException configNotFoundException) {
            System.out.println("<<< EXCEPTION CAUGHT");
            if (isErrorOnResolve()) {
                throw configNotFoundException;
            } else {
                return new ConfigValue.ImplError<>(configNotFoundException.getPropertyKey());
            }
        }
    }

    default String resolveString(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveRaw(property, defaultValue, errorIfNotFound);
    }

    default ConfigValue<String> resolveStringConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveConfigValueOrError(() -> new ConfigValue.Impl<>(resolveString(property, defaultValue, errorIfNotFound)));
    }

    default Integer resolveInteger(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Integer.parseInt(tmp) : null;
    }

    default ConfigValue<Integer> resolveIntegerConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveConfigValueOrError(() -> new ConfigValue.Impl<>(resolveInteger(property, defaultValue, errorIfNotFound)));
    }

    default Boolean resolveBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Boolean.parseBoolean(tmp) : null;
    }

    default ConfigValue<Boolean> resolveBooleanConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveConfigValueOrError(() -> new ConfigValue.Impl<>(resolveBoolean(property, defaultValue, errorIfNotFound)));
    }

    default Long resolveLong(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Long.parseLong(tmp) : null;
    }

    default ConfigValue<Long> resolveLongConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveConfigValueOrError(() -> new ConfigValue.Impl<>(resolveLong(property, defaultValue, errorIfNotFound)));
    }

    default Double resolveDouble(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Double.parseDouble(tmp) : null;
    }

    default ConfigValue<Double> resolveDoubleConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveConfigValueOrError(() -> new ConfigValue.Impl<>(resolveDouble(property, defaultValue, errorIfNotFound)));
    }

}