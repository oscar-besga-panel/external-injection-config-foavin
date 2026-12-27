package external.injection.config.foavin.provider;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.*;

/**
 * Provider for basic configuration values
 */
public interface ConfigProvider {

    String DEFAULT_NONE = external.injection.config.foavin.Config.NONE; //"__NO0NES_null__";

    String NO_DEFAULT_VALUE = null;

    boolean NO_ERROR_IF_NOT_FOUND = false;


    /**
     * Get the raw String value of a property
     * Can return null or empty
     * @param property Property name
     * @return Value, either a String, null or empty
     */
    @Nullable
    String getRaw(String property);

    /**
     * Optionally executed when the properties underneath the provider change
     * By default does nothing
     */
    default void changeEvent() {}

    /**
     * Resolve the property name calling getRaw method
     * If null, it reverts to the default value
     * If null (even with the default value) and errorIfNotFound, a ConfigNotFoundException is thrown
     * ONLY REIMPLEMENT IF KNOW WHAT YOU ARE DOING
     * The value @Config.NONE is a placeholder for null values in the default values.
     *
     * @param key Property name
     * @param defaultValue Default value if not value found
     * @param errorIfNotFound if throw exception or allow null/empty values
     * @throws ConfigNotFoundException if configured and value is empty or null (even with default value)
     * @return property value, or null/empy
     */
    default String resolveRaw(String key, String defaultValue, boolean errorIfNotFound) {
        String result = getRaw(key);
        if (result == null && !DEFAULT_NONE.equals(defaultValue) && defaultValue != null) {
            result = defaultValue;
        }
        if (result == null && errorIfNotFound) {
            throw new ConfigNotFoundException(key);
        }
        return result;
    }

    /**
     * Resolves a string by resolveRaw
     */
    @Nullable
    default String resolveRawString(String property, String defaultValue, boolean errorIfNotFound) {
        return resolveRaw(property, defaultValue, errorIfNotFound);
    }

    /**
     * Resolves a string by resolveRaw
     */
    default String resolveString(String property) {
        return resolveString(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string by resolveRaw
     */
    default String resolveString(String property, String defaultValue) {
        return resolveString(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string by resolveRaw
     */
    default String resolveString(String property, boolean errorIfNotFound) {
        return resolveString(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a string by resolveRaw
     */
    default String resolveString(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRawString(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : "";
    }

    /**
     * Resolves a ConfigValue with string by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<String> resolveStringConfigValue(String property) {
        return resolveStringConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<String> resolveStringConfigValue(String property, String defaultValue) {
        return resolveStringConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<String> resolveStringConfigValue(String property, boolean errorIfNotFound) {
        return resolveStringConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with string by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<String> resolveStringConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawString(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a boolean by resolveRaw
     */
    @Nullable
    default Boolean resolveRawBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Boolean.parseBoolean(tmp) : null;
    }

    /**
     * Resolves a boolean by resolveRaw
     */
    default Boolean resolveBoolean(String property) {
        return resolveBoolean(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a boolean by resolveRaw
     */
    default Boolean resolveBoolean(String property, String defaultValue) {
        return resolveBoolean(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a boolean by resolveRaw
     */
    default Boolean resolveBoolean(String property, boolean errorIfNotFound) {
        return resolveBoolean(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a boolean by resolveRaw
     */
    default Boolean resolveBoolean(String property, String defaultValue, boolean errorIfNotFound) {
        Boolean tmp = resolveRawBoolean(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : Boolean.FALSE;
    }

    /**
     * Resolves a ConfigValue with boolean by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Boolean> resolveBooleanConfigValue(String property) {
        return resolveBooleanConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with boolean by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Boolean> resolveBooleanConfigValue(String property, String defaultValue) {
        return resolveBooleanConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with boolean by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Boolean> resolveBooleanConfigValue(String property, boolean errorIfNotFound) {
        return resolveBooleanConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with boolean by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Boolean> resolveBooleanConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawBoolean(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a char by resolveRaw
     */
    @Nullable
    default Character resolveRawCharacter(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return (tmp != null && !tmp.isEmpty()) ? tmp.charAt(0) : null;
    }

    /**
     * Resolves a char by resolveRaw
     */
    default Character resolveCharacter(String property) {
        return resolveCharacter(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a char by resolveRaw
     */
    default Character resolveCharacter(String property, String defaultValue) {
        return resolveCharacter(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a char by resolveRaw
     */
    default Character resolveCharacter(String property, boolean errorIfNotFound) {
        return resolveCharacter(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a char by resolveRaw
     */
    default Character resolveCharacter(String property, String defaultValue, boolean errorIfNotFound) {
        Character tmp = resolveRawCharacter(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : Character.MIN_VALUE;
    }

    /**
     * Resolves a ConfigValue with char by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Character> resolveCharacterConfigValue(String property) {
        return resolveCharacterConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with char by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Character> resolveCharacterConfigValue(String property, String defaultValue) {
        return resolveCharacterConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with char by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Character> resolveCharacterConfigValue(String property, boolean errorIfNotFound) {
        return resolveCharacterConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with char by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Character> resolveCharacterConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawCharacter(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a byte by resolveRaw
     */
    @Nullable
    default Byte resolveRawByte(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Byte.parseByte(tmp) : null;
    }

    /**
     * Resolves a byte by resolveRaw
     */
    default Byte resolveByte(String property) {
        return resolveByte(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a byte by resolveRaw
     */
    default Byte resolveByte(String property, String defaultValue) {
        return resolveByte(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a byte by resolveRaw
     */
    default Byte resolveByte(String property, boolean errorIfNotFound) {
        return resolveByte(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a byte by resolveRaw
     */
    default Byte resolveByte(String property, String defaultValue, boolean errorIfNotFound) {
        Byte tmp = resolveRawByte(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0;
    }

    /**
     * Resolves a ConfigValue with byte by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Byte> resolveByteConfigValue(String property) {
        return resolveByteConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with byte by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Byte> resolveByteConfigValue(String property, String defaultValue) {
        return resolveByteConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with byte by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Byte> resolveByteConfigValue(String property, boolean errorNotFound) {
        return resolveByteConfigValue(property, NO_DEFAULT_VALUE, errorNotFound);
    }

    /**
     * Resolves a ConfigValue with byte by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Byte> resolveByteConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawByte(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a short by resolveRaw
     */
    @Nullable
    default Short resolveRawShort(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Short.parseShort(tmp) : null;
    }

    /**
     * Resolves a short by resolveRaw
     */
    default Short resolveShort(String property) {
        return resolveShort(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a short by resolveRaw
     */
    default Short resolveShort(String property, String defaultValue) {
        return resolveShort(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a short by resolveRaw
     */
    default Short resolveShort(String property, boolean errorIfNotFound) {
        return resolveShort(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a short by resolveRaw
     */
    default Short resolveShort(String property, String defaultValue, boolean errorIfNotFound) {
        Short tmp = resolveRawShort(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0;
    }

    /**
     * Resolves a ConfigValue with short by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Short> resolveShortConfigValue(String property) {
        return resolveShortConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with short by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Short> resolveShortConfigValue(String property, String defaultValue) {
        return resolveShortConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with short by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Short> resolveShortConfigValue(String property, boolean errorIfNotFound) {
        return resolveShortConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with short by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Short> resolveShortConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawShort(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves an integer by resolveRaw
     */
    @Nullable
    default Integer resolveRawInteger(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Integer.parseInt(tmp) : null;
    }

    /**
     * Resolves an integer by resolveRaw
     */
    default Integer resolveInteger(String property) {
        return resolveInteger(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves an integer by resolveRaw
     */
    default Integer resolveInteger(String property, String defaultValue) {
        return resolveInteger(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves an integer by resolveRaw
     */
    default Integer resolveInteger(String property, boolean errorIfNotFound) {
        return resolveInteger(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves an integer by resolveRaw
     */
    default Integer resolveInteger(String property, String defaultValue, boolean errorIfNotFound) {
        Integer tmp = resolveRawInteger(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0;
    }

    /**
     * Resolves a ConfigValue with integer by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Integer> resolveIntegerConfigValue(String property) {
        return resolveIntegerConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with integer by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Integer> resolveIntegerConfigValue(String property, String defaultValue) {
        return resolveIntegerConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with integer by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Integer> resolveIntegerConfigValue(String property, boolean errorIfNotFound) {
        return resolveIntegerConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with integer by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Integer> resolveIntegerConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawInteger(property, defaultValue, errorIfNotFound));
    }

    @Nullable
    default Long resolveRawLong(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Long.parseLong(tmp) : null;
    }

    /**
     * Resolves a long by resolveRaw
     */
    default Long resolveLong(String property) {
        return resolveLong(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a long by resolveRaw
     */
    default Long resolveLong(String property, String defaultValue) {
        return resolveLong(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a long by resolveRaw
     */
    default Long resolveLong(String property, boolean errorIfNotFound) {
        return resolveLong(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a long by resolveRaw
     */
    default Long resolveLong(String property, String defaultValue, boolean errorIfNotFound) {
        Long tmp = resolveRawLong(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0L;
    }

    /**
     * Resolves a ConfigValue with long by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Long> resolveLongConfigValue(String property) {
        return resolveLongConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with long by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Long> resolveLongConfigValue(String property, String defaultValue) {
        return resolveLongConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with long by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Long> resolveLongConfigValue(String property, boolean errorIfNotFound) {
        return resolveLongConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with long by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Long> resolveLongConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawLong(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a float by resolveRaw
     */
    @Nullable
    default Float resolveRawFloat(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Float.parseFloat(tmp) : null;
    }

    /**
     * Resolves a float by resolveRaw
     */
    default Float resolveFloat(String property) {
        return resolveFloat(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a float by resolveRaw
     */
    default Float resolveFloat(String property, String defaultValue) {
        return resolveFloat(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a float by resolveRaw
     */
    default Float resolveFloat(String property, boolean errorIfNotFound) {
        return resolveFloat(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a float by resolveRaw
     */
    default Float resolveFloat(String property, String defaultValue, boolean errorIfNotFound) {
        Float tmp = resolveRawFloat(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0.0f;
    }

    /**
     * Resolves a ConfigValue with float by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Float> resolveFloatConfigValue(String property) {
        return resolveFloatConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with float by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Float> resolveFloatConfigValue(String property, String defaultValue) {
        return resolveFloatConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with float by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Float> resolveFloatConfigValue(String property, boolean errorIfNotFound) {
        return resolveFloatConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with float by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Float> resolveFloatConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawFloat(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a double by resolveRaw
     */
    @Nullable
    default Double resolveRawDouble(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Double.parseDouble(tmp) : null;
    }

    /**
     * Resolves a double by resolveRaw
     */
    default Double resolveDouble(String property) {
        return resolveDouble(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a double by resolveRaw
     */
    default Double resolveDouble(String property, String defaultValue) {
        return resolveDouble(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a double by resolveRaw
     */
    default Double resolveDouble(String property, boolean errorIfNotFound) {
        return resolveDouble(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a double by resolveRaw
     */
    default Double resolveDouble(String property, String defaultValue, boolean errorIfNotFound) {
        Double tmp = resolveRawDouble(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : 0.0d;
    }

    /**
     * Resolves a ConfigValue with double by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Double> resolveDoubleConfigValue(String property) {
        return resolveDoubleConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with double by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Double> resolveDoubleConfigValue(String property, String defaultValue) {
        return resolveDoubleConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with double by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Double> resolveDoubleConfigValue(String property, boolean errorIfNotFound) {
        return resolveDoubleConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with double by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Double> resolveDoubleConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawDouble(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a string list by resolveRaw
     * It must be a,b,c
     */
    @Nullable
    default List<String> resolveRawStringList(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return parseStringList(tmp);
    }

    default List<String> parseStringList(String value) {
        if (value == null) {
            return null;
        } else if (value.isBlank()) {
            return (List<String>) Collections.EMPTY_LIST;
        } else {
            return List.of(value.split(","));
        }
    }

    /**
     * Resolves a string list by resolveRaw
     * It must be a,b,c
     */
    default List<String> resolveStringList(String property) {
        return resolveStringList(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string list by resolveRaw
     * It must be a,b,c
     */
    default List<String> resolveStringList(String property, String defaultValue) {
        return resolveStringList(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string list by resolveRaw
     * It must be a,b,c
     */
    default List<String> resolveStringList(String property, boolean errorIfNotFound) {
        return resolveStringList(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }


    /**
     * Resolves a string list by resolveRaw
     * It must be a,b,c
     */
    default List<String> resolveStringList(String property, String defaultValue, boolean errorIfNotFound) {
        List<String> tmp = resolveRawStringList(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : (List<String>) Collections.EMPTY_LIST;
    }

    /**
     * Resolves a ConfigValue with string list by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<List<String>> resolveStringListConfigValue(String property) {
        return resolveStringListConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string list by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<List<String>> resolveStringListConfigValue(String property, String defaultValue) {
        return resolveStringListConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string list by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<List<String>> resolveStringListConfigValue(String property, boolean errorIfNotFound) {
        return resolveStringListConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with string list by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<List<String>> resolveStringListConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawStringList(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a string map by resolveRaw
     * It must be a=1,b=2,c=3
     */
    @Nullable
    default Map<String,String> resolveRawStringMap(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return parseStringMap(tmp);
    }

    default Map<String,String> parseStringMap(String value) {
        Map<String, String> tmpMap = new HashMap<>();
        if (value == null) {
            return null;
        } else if (value.isBlank()) {
            return (Map<String,String>) Collections.EMPTY_MAP;
        } else {
            String[] mapArray = value.split(",");
            for (String pairData : mapArray) {
                String[] keyValue = pairData.split("=");
                if (keyValue.length == 2) {
                    tmpMap.put(keyValue[0], keyValue[1]);
                } else {
                    tmpMap.put(pairData, "");
                }
            }
        }
        return Collections.unmodifiableMap(tmpMap);
    }


    /**
     * Resolves a string map by resolveRaw
     * It must be a=1,b=2,c=3
     */
    default Map<String,String> resolveStringMap(String property) {
        return resolveStringMap(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string map by resolveRaw
     * It must be a=1,b=2,c=3
     */
    default Map<String,String> resolveStringMap(String property, String defaultValue) {
        return resolveStringMap(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a string map by resolveRaw
     * It must be a=1,b=2,c=3
     */
    default Map<String,String> resolveStringMap(String property, boolean errorIfNotFound) {
        return resolveStringMap(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a string map by resolveRaw
     * It must be a=1,b=2,c=3
     */
    default Map<String,String> resolveStringMap(String property, String defaultValue, boolean errorIfNotFound) {
        Map<String,String> tmp = resolveRawStringMap(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : (Map<String,String>) Collections.EMPTY_MAP;
    }


    /**
     * Resolves a ConfigValue with string map by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Map<String,String>> resolveStringMapConfigValue(String property) {
        return resolveStringMapConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string map by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Map<String,String>> resolveStringMapConfigValue(String property, String defaultValue) {
        return resolveStringMapConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with string map by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Map<String,String>> resolveStringMapConfigValue(String property, boolean errorIfNotFound) {
        return resolveStringMapConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with string map by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Map<String,String>> resolveStringMapConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawStringMap(property, defaultValue, errorIfNotFound));
    }

    /**
     * Resolves a Duration by resolveRaw
     */
    @Nullable
    default Duration resolveRawDuration(String property, String defaultValue, boolean errorIfNotFound) {
        String tmp = resolveRaw(property, defaultValue, errorIfNotFound);
        return tmp != null ? Duration.parse(tmp) : null;
    }

    /**
     * Resolves a Duration by resolveRaw
     */
    default Duration resolveDuration(String property) {
        return resolveDuration(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a Duration by resolveRaw
     */
    default Duration resolveDuration(String property, String defaultValue) {
        return resolveDuration(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a Duration by resolveRaw
     */
    default Duration resolveDuration(String property, boolean errorIfNotFound) {
        return resolveDuration(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a Duration by resolveRaw
     */
    default Duration resolveDuration(String property, String defaultValue, boolean errorIfNotFound) {
        Duration tmp = resolveRawDuration(property, defaultValue, errorIfNotFound);
        return tmp != null ? tmp : Duration.ZERO;
    }

    /**
     * Resolves a ConfigValue with Duration by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Duration> resolveDurationConfigValue(String property) {
        return resolveDurationConfigValue(property, NO_DEFAULT_VALUE, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with Duration by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Duration> resolveDurationConfigValue(String property, String defaultValue) {
        return resolveDurationConfigValue(property, defaultValue, NO_ERROR_IF_NOT_FOUND);
    }

    /**
     * Resolves a ConfigValue with Duration by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Duration> resolveDurationConfigValue(String property, boolean errorIfNotFound) {
        return resolveDurationConfigValue(property, NO_DEFAULT_VALUE, errorIfNotFound);
    }

    /**
     * Resolves a ConfigValue with Duration by resolveRaw
     * The ConfigValue resolved the value when is accessed
     */
    default ConfigValue<Duration> resolveDurationConfigValue(String property, String defaultValue, boolean errorIfNotFound) {
        return new ConfigValue<>(() -> resolveRawDuration(property, defaultValue, errorIfNotFound));
    }

}