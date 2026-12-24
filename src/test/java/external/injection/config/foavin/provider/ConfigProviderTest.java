package external.injection.config.foavin.provider;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.test.InjectTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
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
    }

    @Test
    void resolveRawRespectsDefaultNoneSentinelAndErrorFlag() {
        assertEquals("fallback", provider.resolveRaw("missing", "fallback", true));
        assertNull(provider.resolveRaw("missing", Config.NONE, false));
        assertNull(provider.resolveRaw("missing", ConfigProvider.NO_DEFAULT_VALUE, ConfigProvider.NO_ERROR_IF_NOT_FOUND));

        ConfigNotFoundException ex = assertThrows(
                ConfigNotFoundException.class,
                () -> provider.resolveRaw("missing", Config.NONE, true));
        assertEquals("missing", ex.getPropertyKey());

        backingStore.put("present", "value");
        assertEquals("value", provider.resolveRaw("present", "fallback", true));
    }

    @Test
    void allOverloadsWorkForString() {
        backingStore.put("s", "hello");
        assertEquals("hello", provider.resolveString("s"));
        assertEquals("hello", provider.resolveString("s", "def"));
        assertEquals("hello", provider.resolveString("s", true));
        assertEquals("hello", provider.resolveString("s", "def", true));

        assertNull(provider.resolveString("missing.s"));
        assertEquals("def", provider.resolveString("missing.s", "def"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveString("missing.s", true));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveString("missing.s", Config.NONE, true));

        assertEquals("hello", provider.resolveStringConfigValue("s").get());
        assertEquals("hello", provider.resolveStringConfigValue("s", "def").get());
        assertEquals("hello", provider.resolveStringConfigValue("s", true).get());
        assertEquals("hello", provider.resolveStringConfigValue("s", "def", true).get());
        assertEquals("def", provider.resolveStringConfigValue("missing.s", "def").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringConfigValue("missing.s", true).get());
    }

    @Test
    void allOverloadsWorkForBoolean() {
        backingStore.put("bool", "true");
        assertEquals(Boolean.TRUE, provider.resolveBoolean("bool"));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("bool", "false"));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("bool", true));
        assertEquals(Boolean.TRUE, provider.resolveBoolean("bool", "false", true));

        assertNull(provider.resolveBoolean("missing.bool"));
        assertEquals(Boolean.FALSE, provider.resolveBoolean("missing.bool", "false"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveBoolean("missing.bool", true));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveBoolean("missing.bool", Config.NONE, true));

        assertEquals(Boolean.TRUE, provider.resolveBooleanConfigValue("bool").get());
        assertEquals(Boolean.TRUE, provider.resolveBooleanConfigValue("bool", "false").get());
        assertEquals(Boolean.TRUE, provider.resolveBooleanConfigValue("bool", true).get());
        assertEquals(Boolean.TRUE, provider.resolveBooleanConfigValue("bool", "false", true).get());
        assertEquals(Boolean.FALSE, provider.resolveBooleanConfigValue("missing.bool", "false").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveBooleanConfigValue("missing.bool", true).get());
    }

    @Test
    void allOverloadsWorkForCharacter() {
        backingStore.put("ch", "Z");
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("ch"));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("ch", "A"));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("ch", true));
        assertEquals(Character.valueOf('Z'), provider.resolveCharacter("ch", "A", true));

        assertEquals(Character.valueOf('A'), provider.resolveCharacter("missing.ch", "A"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveCharacter("missing.ch", true));

        assertEquals(Character.valueOf('Z'), provider.resolveCharacterConfigValue("ch").get());
        assertEquals(Character.valueOf('Z'), provider.resolveCharacterConfigValue("ch", "A").get());
        assertEquals(Character.valueOf('Z'), provider.resolveCharacterConfigValue("ch", true).get());
        assertEquals(Character.valueOf('Z'), provider.resolveCharacterConfigValue("ch", "A", true).get());
        assertEquals(Character.valueOf('A'), provider.resolveCharacterConfigValue("missing.ch", "A").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveCharacterConfigValue("missing.ch", true).get());
    }

    @Test
    void allOverloadsWorkForByte() {
        backingStore.put("b", "12");
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("b"));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("b", "1"));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("b", true));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByte("b", "1", true));

        assertNull(provider.resolveByte("missing.b"));
        assertEquals(Byte.valueOf((byte) 1), provider.resolveByte("missing.b", "1"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveByte("missing.b", true));

        assertEquals(Byte.valueOf((byte) 12), provider.resolveByteConfigValue("b").get());
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByteConfigValue("b", "1").get());
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByteConfigValue("b", true).get());
        assertEquals(Byte.valueOf((byte) 12), provider.resolveByteConfigValue("b", "1", true).get());
        assertEquals(Byte.valueOf((byte) 1), provider.resolveByteConfigValue("missing.b", "1").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveByteConfigValue("missing.b", true).get());
    }

    @Test
    void allOverloadsWorkForShort() {
        backingStore.put("sh", "1200");
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh"));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", "10"));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", true));
        assertEquals(Short.valueOf((short) 1200), provider.resolveShort("sh", "10", true));

        assertNull(provider.resolveShort("missing.sh"));
        assertEquals(Short.valueOf((short) 10), provider.resolveShort("missing.sh", "10"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveShort("missing.sh", true));

        assertEquals(Short.valueOf((short) 1200), provider.resolveShortConfigValue("sh").get());
        assertEquals(Short.valueOf((short) 1200), provider.resolveShortConfigValue("sh", "10").get());
        assertEquals(Short.valueOf((short) 1200), provider.resolveShortConfigValue("sh", true).get());
        assertEquals(Short.valueOf((short) 1200), provider.resolveShortConfigValue("sh", "10", true).get());
        assertEquals(Short.valueOf((short) 10), provider.resolveShortConfigValue("missing.sh", "10").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveShortConfigValue("missing.sh", true).get());
    }

    @Test
    void allOverloadsWorkForInteger() {
        backingStore.put("i", "8080");
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i"));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", "80"));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", true));
        assertEquals(Integer.valueOf(8080), provider.resolveInteger("i", "80", true));

        assertNull(provider.resolveInteger("missing.i"));
        assertEquals(Integer.valueOf(80), provider.resolveInteger("missing.i", "80"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveInteger("missing.i", true));

        assertEquals(Integer.valueOf(8080), provider.resolveIntegerConfigValue("i").get());
        assertEquals(Integer.valueOf(8080), provider.resolveIntegerConfigValue("i", "80").get());
        assertEquals(Integer.valueOf(8080), provider.resolveIntegerConfigValue("i", true).get());
        assertEquals(Integer.valueOf(8080), provider.resolveIntegerConfigValue("i", "80", true).get());
        assertEquals(Integer.valueOf(80), provider.resolveIntegerConfigValue("missing.i", "80").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveIntegerConfigValue("missing.i", true).get());
    }

    @Test
    void allOverloadsWorkForLong() {
        backingStore.put("l", "9000000000");
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l"));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", "100"));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", true));
        assertEquals(Long.valueOf(9000000000L), provider.resolveLong("l", "100", true));

        assertNull(provider.resolveLong("missing.l"));
        assertEquals(Long.valueOf(100L), provider.resolveLong("missing.l", "100"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveLong("missing.l", true));

        assertEquals(Long.valueOf(9000000000L), provider.resolveLongConfigValue("l").get());
        assertEquals(Long.valueOf(9000000000L), provider.resolveLongConfigValue("l", "100").get());
        assertEquals(Long.valueOf(9000000000L), provider.resolveLongConfigValue("l", true).get());
        assertEquals(Long.valueOf(9000000000L), provider.resolveLongConfigValue("l", "100", true).get());
        assertEquals(Long.valueOf(100L), provider.resolveLongConfigValue("missing.l", "100").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveLongConfigValue("missing.l", true).get());
    }

    @Test
    void allOverloadsWorkForFloat() {
        backingStore.put("f", "1.5");
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f"));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", "2.5"));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", true));
        assertEquals(Float.valueOf(1.5f), provider.resolveFloat("f", "2.5", true));

        assertNull(provider.resolveFloat("missing.f"));
        assertEquals(Float.valueOf(2.5f), provider.resolveFloat("missing.f", "2.5"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveFloat("missing.f", true));

        assertEquals(Float.valueOf(1.5f), provider.resolveFloatConfigValue("f").get());
        assertEquals(Float.valueOf(1.5f), provider.resolveFloatConfigValue("f", "2.5").get());
        assertEquals(Float.valueOf(1.5f), provider.resolveFloatConfigValue("f", true).get());
        assertEquals(Float.valueOf(1.5f), provider.resolveFloatConfigValue("f", "2.5", true).get());
        assertEquals(Float.valueOf(2.5f), provider.resolveFloatConfigValue("missing.f", "2.5").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveFloatConfigValue("missing.f", true).get());
    }

    @Test
    void allOverloadsWorkForDouble() {
        backingStore.put("d", "3.14");
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d"));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", "6.28"));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", true));
        assertEquals(Double.valueOf(3.14d), provider.resolveDouble("d", "6.28", true));

        assertNull(provider.resolveDouble("missing.d"));
        assertEquals(Double.valueOf(6.28d), provider.resolveDouble("missing.d", "6.28"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDouble("missing.d", true));

        assertEquals(Double.valueOf(3.14d), provider.resolveDoubleConfigValue("d").get());
        assertEquals(Double.valueOf(3.14d), provider.resolveDoubleConfigValue("d", "6.28").get());
        assertEquals(Double.valueOf(3.14d), provider.resolveDoubleConfigValue("d", true).get());
        assertEquals(Double.valueOf(3.14d), provider.resolveDoubleConfigValue("d", "6.28", true).get());
        assertEquals(Double.valueOf(6.28d), provider.resolveDoubleConfigValue("missing.d", "6.28").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDoubleConfigValue("missing.d", true).get());
    }

    @Test
    void allOverloadsWorkForStringListIncludingBlankAndNull() {
        backingStore.put("tags", "a,b,c");
        backingStore.put("blank.tags", "   ");

        List<String> list = provider.resolveStringList("tags");
        assertEquals(List.of("a", "b", "c"), list);
        assertThrows(UnsupportedOperationException.class, () -> list.add("d"));

        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", "x,y"));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", true));
        assertEquals(List.of("a", "b", "c"), provider.resolveStringList("tags", "x,y", true));

        assertNull(provider.resolveStringList("missing.tags"));
        assertEquals(List.of("x", "y"), provider.resolveStringList("missing.tags", "x,y"));
        assertEquals(List.of(), provider.resolveStringList("blank.tags"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringList("missing.tags", true));

        assertEquals(List.of("a", "b", "c"), provider.resolveStringListConfigValue("tags").get());
        assertEquals(List.of("a", "b", "c"), provider.resolveStringListConfigValue("tags", "x,y").get());
        assertEquals(List.of("a", "b", "c"), provider.resolveStringListConfigValue("tags", true).get());
        assertEquals(List.of("a", "b", "c"), provider.resolveStringListConfigValue("tags", "x,y", true).get());
        assertEquals(List.of(), provider.resolveStringListConfigValue("blank.tags").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringListConfigValue("missing.tags", true).get());
    }

    @Test
    void allOverloadsWorkForStringMapIncludingBlankAndNull() {
        backingStore.put("headers", "a=1,b=2,flagOnly");
        backingStore.put("blank.headers", "  ");

        Map<String, String> map = provider.resolveStringMap("headers");
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), map);
        assertThrows(UnsupportedOperationException.class, () -> map.put("c", "3"));

        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", "k=v"));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", true));
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMap("headers", "k=v", true));

        assertNull(provider.resolveStringMap("missing.headers"));
        assertEquals(Map.of("k", "v"), provider.resolveStringMap("missing.headers", "k=v"));
        assertEquals(Map.of(), provider.resolveStringMap("blank.headers"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringMap("missing.headers", true));

        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMapConfigValue("headers").get());
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMapConfigValue("headers", "k=v").get());
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMapConfigValue("headers", true).get());
        assertEquals(Map.of("a", "1", "b", "2", "flagOnly", ""), provider.resolveStringMapConfigValue("headers", "k=v", true).get());
        assertEquals(Map.of(), provider.resolveStringMapConfigValue("blank.headers").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveStringMapConfigValue("missing.headers", true).get());
    }

    @Test
    void allOverloadsWorkForDuration() {
        backingStore.put("timeout", "PT5S");

        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout"));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", "PT1S"));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", true));
        assertEquals(Duration.ofSeconds(5), provider.resolveDuration("timeout", "PT1S", true));

        assertNull(provider.resolveDuration("missing.timeout"));
        assertEquals(Duration.ofSeconds(1), provider.resolveDuration("missing.timeout", "PT1S"));
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDuration("missing.timeout", true));

        assertEquals(Duration.ofSeconds(5), provider.resolveDurationConfigValue("timeout").get());
        assertEquals(Duration.ofSeconds(5), provider.resolveDurationConfigValue("timeout", "PT1S").get());
        assertEquals(Duration.ofSeconds(5), provider.resolveDurationConfigValue("timeout", true).get());
        assertEquals(Duration.ofSeconds(5), provider.resolveDurationConfigValue("timeout", "PT1S", true).get());
        assertEquals(Duration.ofSeconds(1), provider.resolveDurationConfigValue("missing.timeout", "PT1S").get());
        assertThrows(ConfigNotFoundException.class, () -> provider.resolveDurationConfigValue("missing.timeout", true).get());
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
        ConfigValue<Map<String,String>> mapCv = provider.resolveStringMapConfigValue("lazy.map", Config.NONE, false);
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