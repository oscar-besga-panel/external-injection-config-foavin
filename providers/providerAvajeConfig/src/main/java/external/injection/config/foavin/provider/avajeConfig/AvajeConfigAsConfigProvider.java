package external.injection.config.foavin.provider.avajeConfig;

import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.provider.ConfigProvider;
import io.avaje.config.Config;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class AvajeConfigAsConfigProvider implements ConfigProvider {

    private static final String DEFAULT_NONE = external.injection.config.foavin.Config.NONE; //"__NO0NES_null__";

    public AvajeConfigAsConfigProvider() {
        Config.onChange(event -> this.changeEvent());
    }

    @Override
    public String getRaw(String property) {
        return Config.getNullable(property);
    }

    @Override
    public String resolveString(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                d -> d, Config::get, Config::get);

    }

    @Override
    public Boolean resolveBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Boolean::parseBoolean, Config::getBool, Config::getBool);

    }

    @Override
    public Character resolveCharacter(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? tmp.charAt(0) : null;
    }

    @Override
    public Byte resolveByte(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Byte.parseByte(tmp) : null;
    }

    @Override
    public Short resolveShort(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Short.parseShort(tmp) : null;
    }

    @Override
    public Integer resolveInteger(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Integer::parseInt, Config::getInt, Config::getInt);
    }

    @Override
    public Long resolveLong(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveFromAvajeConfig(property, defaultValue, errorIfNotFound,
                Long::parseLong, Config::getLong, Config::getLong);
    }

    @Override
    public Float resolveFloat(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Float.parseFloat(tmp) : null;
    }

    @Override
    public Double resolveDouble(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Double.parseDouble(tmp) : null;
    }

    @Override
    public List<String> resolveStringList(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp  = resolveString(property, defaultValue, errorIfNotFound);
        return parseStringList(tmp);
    }

    @Override
    public Map<String,String> resolveStringMap(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveString(property, defaultValue, errorIfNotFound);
        return parseStringMap(tmp);
    }

    @Override
    public Duration resolveDuration(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveString(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? Duration.parse(tmp) : null;
    }

    <T> T resolveFromAvajeConfig(String property, String defaultValue, boolean errorIfNotFound,
                                 Function<String, T> funParseDefault,
                                 Function<String, T> funGetFromConfig,
                                 BiFunction<String, T, T> funGetFromConfigWithDefault) {
        try {
            if (defaultValue == null || DEFAULT_NONE.equals(defaultValue)) {
                return funGetFromConfig.apply(property);
            } else {
                return funGetFromConfigWithDefault.apply(property, funParseDefault.apply(defaultValue) );
            }
        } catch (IllegalStateException ise) {
            throw new ConfigNotFoundException(property,ise);
        }
    }


}
