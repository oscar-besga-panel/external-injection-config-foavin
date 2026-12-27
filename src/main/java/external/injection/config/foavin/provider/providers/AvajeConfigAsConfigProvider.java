package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.provider.ConfigProvider;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Provider adapted for Avaje Config and io.avaje.config.Config
 * CAUTION! For this to work, you must include 'io.avaje:avaje-config' in your classpath (here is compile only)
 *
 */
public class AvajeConfigAsConfigProvider implements ConfigProvider {

    private static final String DEFAULT_NONE = external.injection.config.foavin.Config.NONE; //"__NO0NES_null__";

    public AvajeConfigAsConfigProvider() {
        io.avaje.config.Config.onChange(event -> this.changeEvent());
    }

    @Override
    @Nullable
    public String getRaw(String property) {
        return io.avaje.config.Config.getNullable(property);
    }

    @Override
    @Nullable
    public String resolveRawString(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                d -> d, io.avaje.config.Config::get, io.avaje.config.Config::get);

    }

    @Override
    @Nullable
    public Boolean resolveRawBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Boolean::parseBoolean, io.avaje.config.Config::getBool, io.avaje.config.Config::getBool);

    }

    @Override
    @Nullable
    public Character resolveRawCharacter(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? tmp.charAt(0) : null;
    }

    @Override
    @Nullable
    public Byte resolveRawByte(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Byte.parseByte(tmp) : null;
    }

    @Override
    @Nullable
    public Short resolveRawShort(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Short.parseShort(tmp) : null;
    }

    @Override
    @Nullable
    public Integer resolveRawInteger(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Integer::parseInt, io.avaje.config.Config::getInt, io.avaje.config.Config::getInt);
    }

    @Override
    @Nullable
    public Long resolveRawLong(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Long::parseLong, io.avaje.config.Config::getLong, io.avaje.config.Config::getLong);
    }

    @Override
    @Nullable
    public Float resolveRawFloat(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Float.parseFloat(tmp) : null;
    }

    @Override
    @Nullable
    public Double resolveRawDouble(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Double.parseDouble(tmp) : null;
    }

    @Override
    @Nullable
    public List<String> resolveRawStringList(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return parseStringList(tmp);
    }

    @Override
    @Nullable
    public Map<String,String> resolveRawStringMap(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveString(property, defaultValue, errorIfNotFound);
        return parseStringMap(tmp);
    }

    @Override
    @Nullable
    public Duration resolveRawDuration(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Duration.parse(tmp) : null;
    }

    <T> T resolveFromAvajeConfig(String property, String defaultValue, boolean errorIfNotFound,
                                 Function<String, T> funParseDefault,
                                 Function<String, T> funGetFromConfig,
                                 BiFunction<String, T, T> funGetFromConfigWithDefault) {
        T value = null;
        try {
            if (defaultValue == null || DEFAULT_NONE.equals(defaultValue)) {
                value = funGetFromConfig.apply(property);
            } else {
                value = funGetFromConfigWithDefault.apply(property, funParseDefault.apply(defaultValue) );
            }
            if (value == null && errorIfNotFound) {
                throw new ConfigNotFoundException(property);
            }
            return value;
        } catch (IllegalStateException ise) {
            if (errorIfNotFound) {
                throw new ConfigNotFoundException(property, ise);
            } else {
                return null;
            }
        }
    }

}
