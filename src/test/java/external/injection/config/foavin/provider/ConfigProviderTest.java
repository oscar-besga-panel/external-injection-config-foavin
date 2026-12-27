package external.injection.config.foavin.provider;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.test.InjectTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@InjectTest
class ConfigProviderTest {

    private Map<String, String> backingStore;
    private AtomicInteger rawCalls;
    private ConfigProvider provider;

    @BeforeEach
    void setUp() {
        backingStore = new HashMap<>();
        rawCalls = new AtomicInteger();
        provider = key -> {
            rawCalls.incrementAndGet();
            return backingStore.get(key);
        };
    }

    @Test
    void changeEventDefaultIsNoOp() {
        assertDoesNotThrow(() -> provider.changeEvent());
        assertEquals(0, rawCalls.get());
    }

    @Test
    void resolveRawCoversAllPrecedenceAndErrorCases() {
        // Missing key: no default, no error -> null
        assertNull(provider.resolveRaw("missing", ConfigProvider.NO_DEFAULT_VALUE, ConfigProvider.NO_ERROR_IF_NOT_FOUND));
        // Missing key: Config.NONE sentinel, no error -> null
        assertNull(provider.resolveRaw("missing", Config.NONE, false));
        // Missing key: explicit default, errorIfNotFound=true -> default wins
        assertEquals("fallback", provider.resolveRaw("missing", "fallback", true));
        // Missing key: no default, errorIfNotFound=true -> throws
        ConfigNotFoundException ex1 = assertThrows(
                ConfigNotFoundException.class,
                () -> provider.resolveRaw("missing", null, true));
        assertEquals("missing", ex1.getPropertyKey());
        // Missing key: Config.NONE, errorIfNotFound=true -> throws
        ConfigNotFoundException ex2 = assertThrows(
                ConfigNotFoundException.class,
                () -> provider.resolveRaw("missing", Config.NONE, true));
        assertEquals("missing", ex2.getPropertyKey());

        // Present key overrides default even when errorIfNotFound=true
        backingStore.put("present", "value");
        assertEquals("value", provider.resolveRaw("present", "fallback", true));

        // Present empty string is NOT treated as null
        backingStore.put("empty", "");
        assertEquals("", provider.resolveRaw("empty", "fallback", true));
    }

    @Test
    void resolveRawStringAllCases() {
        assertNull(provider.resolveRawString("k", null, false));
        assertNull(provider.resolveRawString("k", Config.NONE, false));
        assertEquals("def", provider.resolveRawString("k", "def", false));
        assertEquals("def", provider.resolveRawString("k", "def", true));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawString("k", null, true));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawString("k", Config.NONE, true));

        backingStore.put("k", "hello");
        assertEquals("hello", provider.resolveRawString("k", "def", true));
    }

    @Test
    void resolveStringAndConfigValueAllCases() {
        assertEquals("", provider.resolveString("missing"));
        assertEquals("", provider.resolveString("missing", Config.NONE));
        assertEquals("def", provider.resolveString("missing", "def"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveString("missing", true));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveString("missing", Config.NONE, true));
        assertEquals("def", provider.resolveString("missing", "def", true));

        assertNull(provider.resolveStringConfigValue("missing").get());
        assertNull(provider.resolveStringConfigValue("missing", Config.NONE).get());
        assertEquals("def", provider.resolveStringConfigValue("missing", "def").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringConfigValue("missing", true).get());

        backingStore.put("k", "hello");
        assertEquals("hello", provider.resolveString("k"));
        assertEquals("hello", provider.resolveString("k", "def"));
        assertEquals("hello", provider.resolveString("k", true));
        assertEquals("hello", provider.resolveString("k", "def", true));
        assertEquals("hello", provider.resolveStringConfigValue("k").get());
    }

    @Test
    void resolveRawBooleanAndOverloadsAllCases() {
        assertNull(provider.resolveRawBoolean("b", null, false));
        assertNull(provider.resolveRawBoolean("b", Config.NONE, false));
        assertEquals(Boolean.TRUE, provider.resolveRawBoolean("b", "true", false));
        assertEquals(Boolean.FALSE, provider.resolveRawBoolean("b", "not-a-bool", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawBoolean("b", Config.NONE, true));

        assertEquals(Boolean.FALSE, provider.resolveBoolean("b"));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("b", "true"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveBoolean("b", true));
        assertNull(provider.resolveBooleanConfigValue("b").get());

        backingStore.put("b", "true");
        assertEquals(Boolean.TRUE, provider.resolveRawBoolean("b", "false", true));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("b"));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("b", "false"));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("b", true));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("b", "false", true));
        assertEquals(Boolean.TRUE, provider.resolveBooleanConfigValue("b").get());
    }

    @Test
    void resolveRawCharacterAndOverloadsAllCases() {
        assertNull(provider.resolveRawCharacter("c", null, false));
        assertNull(provider.resolveRawCharacter("c", Config.NONE, false));
        assertEquals(Character.valueOf('A'), provider.resolveRawCharacter("c", "ABC", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawCharacter("c", Config.NONE, true));

        // Empty string returns null from resolveRawCharacter (matching current implementation)
        backingStore.put("c", "");
        assertNull(provider.resolveRawCharacter("c", "A", false));
        assertEquals(Character.MIN_VALUE, provider.resolveCharacter("c"));

        assertEquals(Character.MIN_VALUE, provider.resolveCharacter("missing"));
        assertEquals(Character.valueOf('X'), provider.resolveCharacter("missing", "XYZ"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveCharacter("missing", true));
        assertNull(provider.resolveCharacterConfigValue("missing").get());

        backingStore.put("c", "Zebra");
        assertEquals(Character.valueOf('Z'), provider.resolveRawCharacter("c", "A", true));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("c"));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("c", "A"));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("c", true));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("c", "A", true));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacterConfigValue("c").get());
    }

    @Test
    void resolveRawByteAndOverloadsAllCases() {
        assertNull(provider.resolveRawByte("by", null, false));
        assertNull(provider.resolveRawByte("by", Config.NONE, false));
        assertEquals(Byte.valueOf((byte) 7), provider.resolveRawByte("by", "7", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawByte("by", Config.NONE, true));

        assertEquals(Byte.valueOf((byte) 0), provider.resolveByte("by"));
        assertEquals(Byte.valueOf((byte) 7), provider.resolveByte("by", "7"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveByte("by", true));
        assertNull(provider.resolveByteConfigValue("by").get());

        backingStore.put("by", "12");
        assertEquals(Byte.valueOf((byte) 12), provider.resolveRawByte("by", "1", true));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("by"));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("by", "1"));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("by", true));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("by", "1", true));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByteConfigValue("by").get());

        backingStore.put("bad.by", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawByte("bad.by", null, false));
    }

    @Test
    void resolveRawShortAndOverloadsAllCases() {
        assertNull(provider.resolveRawShort("sh", null, false));
        assertNull(provider.resolveRawShort("sh", Config.NONE, false));
        assertEquals(Short.valueOf((short) 25), provider.resolveRawShort("sh", "25", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawShort("sh", Config.NONE, true));

        assertEquals(Short.valueOf((short) 0), provider.resolveShort("sh"));
        assertEquals(Short.valueOf((short) 25), provider.resolveShort("sh", "25"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveShort("sh", true));
        assertNull(provider.resolveShortConfigValue("sh").get());

        backingStore.put("sh", "1200");
        assertEquals(Short.valueOf((short) 1200), provider.resolveRawShort("sh", "10", true));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh"));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", "10"));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", true));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", "10", true));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShortConfigValue("sh").get());

        backingStore.put("bad.sh", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawShort("bad.sh", null, false));
    }

    @Test
    void resolveRawIntegerAndOverloadsAllCases() {
        assertNull(provider.resolveRawInteger("i", null, false));
        assertNull(provider.resolveRawInteger("i", Config.NONE, false));
        assertEquals(Integer.valueOf(80), provider.resolveRawInteger("i", "80", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawInteger("i", Config.NONE, true));

        assertEquals(Integer.valueOf(0), provider.resolveInteger("i"));
        assertEquals(Integer.valueOf(80), provider.resolveInteger("i", "80"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveInteger("i", true));
        assertNull(provider.resolveIntegerConfigValue("i").get());

        backingStore.put("i", "8080");
        assertEquals(Integer.valueOf(8080), provider.resolveRawInteger("i", "80", true));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i"));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", "80"));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", true));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", "80", true));
        assertEquals(Integer.valueOf(8080), provider.resolveIntegerConfigValue("i").get());

        backingStore.put("bad.i", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawInteger("bad.i", null, false));
    }

    @Test
    void resolveRawLongAndOverloadsAllCases() {
        assertNull(provider.resolveRawLong("l", null, false));
        assertNull(provider.resolveRawLong("l", Config.NONE, false));
        assertEquals(Long.valueOf(100L), provider.resolveRawLong("l", "100", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawLong("l", Config.NONE, true));

        assertEquals(Long.valueOf(0L), provider.resolveLong("l"));
        assertEquals(Long.valueOf(100L), provider.resolveLong("l", "100"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveLong("l", true));
        assertNull(provider.resolveLongConfigValue("l").get());

        backingStore.put("l", "9000000000");
        assertEquals(Long.valueOf(9000000000L), provider.resolveRawLong("l", "100", true));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l"));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", "100"));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", true));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", "100", true));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLongConfigValue("l").get());

        backingStore.put("bad.l", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawLong("bad.l", null, false));
    }

    @Test
    void resolveRawFloatAndOverloadsAllCases() {
        assertNull(provider.resolveRawFloat("f", null, false));
        assertNull(provider.resolveRawFloat("f", Config.NONE, false));
        assertEquals(Float.valueOf(2.5f), provider.resolveRawFloat("f", "2.5", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawFloat("f", Config.NONE, true));

        assertEquals(Float.valueOf(0.0f), provider.resolveFloat("f"));
        assertEquals(Float.valueOf(2.5f), provider.resolveFloat("f", "2.5"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveFloat("f", true));
        assertNull(provider.resolveFloatConfigValue("f").get());

        backingStore.put("f", "1.5");
        assertEquals(Float.valueOf(1.5f), provider.resolveRawFloat("f", "2.5", true));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f"));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", "2.5"));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", true));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", "2.5", true));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloatConfigValue("f").get());

        backingStore.put("bad.f", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawFloat("bad.f", null, false));
    }

    @Test
    void resolveRawDoubleAndOverloadsAllCases() {
        assertNull(provider.resolveRawDouble("d", null, false));
        assertNull(provider.resolveRawDouble("d", Config.NONE, false));
        assertEquals(Double.valueOf(6.28d), provider.resolveRawDouble("d", "6.28", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawDouble("d", Config.NONE, true));

        assertEquals(Double.valueOf(0.0d), provider.resolveDouble("d"));
        assertEquals(Double.valueOf(6.28d), provider.resolveDouble("d", "6.28"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDouble("d", true));
        assertNull(provider.resolveDoubleConfigValue("d").get());

        backingStore.put("d", "3.14");
        assertEquals(Double.valueOf(3.14d), provider.resolveRawDouble("d", "6.28", true));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d"));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", "6.28"));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", true));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", "6.28", true));
        assertEquals(Double.valueOf(3.14d), provider.resolveDoubleConfigValue("d").get());

        backingStore.put("bad.d", "nope");
        assertThrows(NumberFormatException.class, () -> provider.resolveRawDouble("bad.d", null, false));
    }

    @Test
    void resolveRawStringListAndOverloadsAllCases() {
        assertNull(provider.resolveRawStringList("tags", null, false));
        assertNull(provider.resolveRawStringList("tags", Config.NONE, false));
        assertEquals(List.of("x", "y"), provider.resolveRawStringList("tags", "x,y", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawStringList("tags", Config.NONE, true));

        backingStore.put("blank.tags", "   ");
        assertEquals(List.of(), provider.resolveRawStringList("blank.tags", "x,y", false));
        assertEquals(List.of(), provider.resolveStringList("blank.tags"));

        assertEquals(List.of(), provider.resolveStringList("missing.tags"));
        assertEquals(List.of("x", "y"), provider.resolveStringList("missing.tags", "x,y"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringList("missing.tags", true));
        assertNull(provider.resolveStringListConfigValue("missing.tags").get());

        backingStore.put("tags", "a,b,c");
        List<String> rawList = provider.resolveRawStringList("tags", "x,y", true);
        assertEquals(List.of("a", "b", "c"), rawList);
        assertThrows(UnsupportedOperationException.class, () -> rawList.add("d"));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags"));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", "x,y"));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", true));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", "x,y", true));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringListConfigValue("tags").get());
    }

    @Test
    void resolveRawStringMapAndOverloadsAllCases() {
        assertNull(provider.resolveRawStringMap("headers", null, false));
        assertNull(provider.resolveRawStringMap("headers", Config.NONE, false));
        assertEquals(Map.of("k", "v"), provider.resolveRawStringMap("headers", "k=v", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawStringMap("headers", Config.NONE, true));

        backingStore.put("blank.headers", "  ");
        assertEquals(Map.of(), provider.resolveRawStringMap("blank.headers", "k=v", false));
        assertEquals(Map.of(), provider.resolveStringMap("blank.headers"));

        assertEquals(Map.of(), provider.resolveStringMap("missing.headers"));
        assertEquals(Map.of("k", "v"), provider.resolveStringMap("missing.headers", "k=v"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringMap("missing.headers", true));
        assertNull(provider.resolveStringMapConfigValue("missing.headers").get());

        backingStore.put("headers", "a=1,b=2,flagOnly");
        Map<String, String> rawMap = provider.resolveRawStringMap("headers", "k=v", true);
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), rawMap);
        assertThrows(UnsupportedOperationException.class, () -> rawMap.put("c", "3"));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers"));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", "k=v"));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", true));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", "k=v", true));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMapConfigValue("headers").get());
    }

    @Test
    void resolveRawDurationAndOverloadsAllCases() {
        assertNull(provider.resolveRawDuration("timeout", null, false));
        assertNull(provider.resolveRawDuration("timeout", Config.NONE, false));
        assertEquals(Duration.ofSeconds(1), provider.resolveRawDuration("timeout", "PT1S", false));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveRawDuration("timeout", Config.NONE, true));

        assertEquals(Duration.ZERO, provider.resolveDuration("timeout"));
        assertEquals(Duration.ofSeconds(1), provider.resolveDuration("timeout", "PT1S"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDuration("timeout", true));
        assertNull(provider.resolveDurationConfigValue("timeout").get());

        backingStore.put("timeout", "PT5S");
        assertEquals(Duration.ofSeconds(5), provider.resolveRawDuration("timeout", "PT1S", true));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout"));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", "PT1S"));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", true));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", "PT1S", true));
        assertEquals(Duration.ofSeconds(5), provider.resolveDurationConfigValue("timeout").get());

        backingStore.put("bad.timeout", "invalid");
        assertThrows(DateTimeParseException.class, () -> provider.resolveRawDuration("bad.timeout", null, false));
    }

    @Test
    void configValueResolversAreLazyUntilAccessed() {
        backingStore.put("lazy.port", "9090");
        backingStore.put("lazy.threads", "3");
        backingStore.put("lazy.list", "x,y");
        backingStore.put("lazy.map", "k1=v1,k2=v2");
        backingStore.put("lazy.dur", "PT2M");

        ConfigValue<String> strCv = provider.resolveStringConfigValue("lazy.port", Config.NONE, false);
        ConfigValue<Boolean> boolCv = provider.resolveBooleanConfigValue("lazy.port", "false", false);
        ConfigValue<Character> charCv = provider.resolveCharacterConfigValue("lazy.port", "9", false);
        ConfigValue<Byte> byteCv = provider.resolveByteConfigValue("lazy.threads", "1", false);
        ConfigValue<Short> shortCv = provider.resolveShortConfigValue("lazy.port", "1", false);
        ConfigValue<Integer> intCv = provider.resolveIntegerConfigValue("lazy.port", Config.NONE, false);
        ConfigValue<Long> longCv = provider.resolveLongConfigValue("lazy.port", Config.NONE, false);
        ConfigValue<Float> floatCv = provider.resolveFloatConfigValue("lazy.port", Config.NONE, false);
        ConfigValue<Double> doubleCv = provider.resolveDoubleConfigValue("lazy.port", Config.NONE, false);
        ConfigValue<List<String>> listCv = provider.resolveStringListConfigValue("lazy.list", Config.NONE, false);
        ConfigValue<Map<String, String>> mapCv = provider.resolveStringMapConfigValue("lazy.map", Config.NONE, false);
        ConfigValue<Duration> durCv = provider.resolveDurationConfigValue("lazy.dur", Config.NONE, false);

        assertEquals(0, rawCalls.get());

        assertEquals("9090", strCv.get());
        assertEquals(Boolean.FALSE, boolCv.get());
        assertEquals(Character.valueOf('9'), charCv.get());
        assertEquals(Byte.valueOf((byte) 3), byteCv.get());
        assertEquals(Short.valueOf((short) 9090), shortCv.get());
        assertEquals(Integer.valueOf(9090), intCv.get());
        assertEquals(Long.valueOf(9090L), longCv.get());
        assertEquals(Float.valueOf(9090f), floatCv.get());
        assertEquals(Double.valueOf(9090d), doubleCv.get());
        assertEquals(List.of("x", "y"), listCv.get());
        assertEquals(Map.of("k1", "v1", "k2", "v2"), mapCv.get());
        assertEquals(Duration.ofMinutes(2), durCv.get());
        assertTrue(rawCalls.get() > 0);
    }
}