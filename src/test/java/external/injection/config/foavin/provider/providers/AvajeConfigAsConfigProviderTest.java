package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AvajeConfigAsConfigProviderTest {

    private AvajeConfigAsConfigProvider provider;

    @BeforeEach
    void setUp() {
        io.avaje.config.Config.asProperties().keySet().forEach(k ->
                io.avaje.config.Config.clearProperty(k.toString()));
        Map<String, String> values = new HashMap<>();
        values.put("cfg.str", "hello");
        values.put("cfg.bool", "true");
        values.put("cfg.char", "Z");
        values.put("cfg.byte", "12");
        values.put("cfg.short", "1200");
        values.put("cfg.int", "8080");
        values.put("cfg.long", "9000000000");
        values.put("cfg.float", "1.5");
        values.put("cfg.double", "3.14");
        values.put("cfg.list", "a,b,c");
        values.put("cfg.map", "k1=v1,k2=v2");
        values.put("cfg.dur", "PT5S");
        values.put("cfg.empty", "");
        io.avaje.config.Config.putAll(values);

        provider = new AvajeConfigAsConfigProvider();
    }

    @Test
    void getRawReturnsValueOrNull() {
        assertEquals("hello", provider.getRaw("cfg.str"));
        assertEquals("", provider.getRaw("cfg.empty"));
        assertNull(provider.getRaw("cfg.missing"));
    }

    @Test
    void resolveRawStringHandlesPresentDefaultNoneAndMissing() {
        assertEquals("hello", provider.resolveRawString("cfg.str", "fallback", true));
        assertEquals("fallback", provider.resolveRawString("cfg.missing", "fallback", false));
    }

    @Test
    void resolveRawStringHandlesPresentNoneAndMissing() {
        assertNull(provider.resolveRawString("cfg.missing", null, false));
        assertNull(provider.resolveRawString("cfg.missing", Config.NONE, false));
        assertThrows(ConfigNotFoundException.class,
                () -> provider.resolveRawString("cfg.missing", Config.NONE, true));
    }

    @Test
    void resolveRawBooleanHandlesPresentAndDefault() {
        assertEquals(Boolean.TRUE, provider.resolveRawBoolean("cfg.bool", "false", true));
        assertEquals(Boolean.FALSE, provider.resolveRawBoolean("cfg.missing", "false", false));
    }


    @Test
    void resolveRawBooleanHandlesPresent() {
        assertNull(provider.resolveRawBoolean("cfg.missing", Config.NONE, false));
        assertThrows(ConfigNotFoundException.class,
                () -> provider.resolveRawBoolean("cfg.missing", Config.NONE, true));
    }

    @Test
    void resolveRawScalarAndCollectionTypes() {
        assertEquals(Character.valueOf('Z'), provider.resolveRawCharacter("cfg.char", "A", true));
        assertEquals(Byte.valueOf((byte) 12), provider.resolveRawByte("cfg.byte", "1", true));
        assertEquals(Short.valueOf((short) 1200), provider.resolveRawShort("cfg.short", "1", true));
        assertEquals(Integer.valueOf(8080), provider.resolveRawInteger("cfg.int", "80", true));
        assertEquals(Long.valueOf(9000000000L), provider.resolveRawLong("cfg.long", "1", true));
        assertEquals(Float.valueOf(1.5f), provider.resolveRawFloat("cfg.float", "0.5", true));
        assertEquals(Double.valueOf(3.14d), provider.resolveRawDouble("cfg.double", "0.5", true));
        assertEquals(List.of("a", "b", "c"), provider.resolveRawStringList("cfg.list", "x,y", true));
        assertEquals(Map.of("k1", "v1", "k2", "v2"), provider.resolveRawStringMap("cfg.map", "a=b", true));
        assertEquals(Duration.ofSeconds(5), provider.resolveRawDuration("cfg.dur", "PT1S", true));
    }

    @Test
    void resolveRawEmptyStringReturnsNullForParsedTypes() {
        assertNull(provider.resolveRawCharacter("cfg.empty", null, false));
        assertNull(provider.resolveRawByte("cfg.empty", null, false));
        assertNull(provider.resolveRawShort("cfg.empty", null, false));
        assertNull(provider.resolveRawFloat("cfg.empty", null, false));
        assertNull(provider.resolveRawDouble("cfg.empty", null, false));
        assertEquals(List.of(), provider.resolveRawStringList("cfg.empty", null, false));
        assertEquals(Map.of(), provider.resolveRawStringMap("cfg.empty", null, false));
        assertNull(provider.resolveRawDuration("cfg.empty", null, false));
    }

    @Test
    void resolveFromAvajeConfigUsesNoDefaultLookupForNullAndConfigNone() {
        AtomicInteger noDefaultCalls = new AtomicInteger();
        AtomicBoolean withDefaultCalled = new AtomicBoolean();

        String r1 = provider.resolveFromAvajeConfig(
                "k", null, false,
                s -> s,
                prop -> {
                    noDefaultCalls.incrementAndGet();
                    return "v1";
                },
                (prop, def) -> {
                    withDefaultCalled.set(true);
                    return def;
                });

        String r2 = provider.resolveFromAvajeConfig(
                "k", Config.NONE, false,
                s -> s,
                prop -> {
                    noDefaultCalls.incrementAndGet();
                    return "v2";
                },
                (prop, def) -> {
                    withDefaultCalled.set(true);
                    return def;
                });

        assertEquals("v1", r1);
        assertEquals("v2", r2);
        assertEquals(2, noDefaultCalls.get());
        assertFalse(withDefaultCalled.get());
    }

    @Test
    void resolveFromAvajeConfigParsesDefaultAndHandlesNullOrIllegalState() {
        Integer parsedDefault = provider.resolveFromAvajeConfig(
                "k", "42", true,
                Integer::parseInt,
                prop -> null,
                (prop, def) -> def);
        assertEquals(42, parsedDefault);

        ConfigNotFoundException missingEx = assertThrows(
                ConfigNotFoundException.class,
                () -> provider.resolveFromAvajeConfig(
                        "missing.key", null, true,
                        s -> s,
                        prop -> null,
                        (prop, def) -> def));
        assertEquals("missing.key", missingEx.getPropertyKey());

        assertNull(provider.resolveFromAvajeConfig(
                "boom.key", null, false,
                s -> s,
                prop -> {
                    throw new IllegalStateException("bad config");
                },
                (prop, def) -> def));

        ConfigNotFoundException causeEx = assertThrows(
                ConfigNotFoundException.class,
                () -> provider.resolveFromAvajeConfig(
                        "boom.key", null, true,
                        s -> s,
                        prop -> {
                            throw new IllegalStateException("bad config");
                        },
                        (prop, def) -> def));
        assertEquals("boom.key", causeEx.getPropertyKey());
        assertInstanceOf(IllegalStateException.class, causeEx.getCause());
    }
}
//```[cite: 11]
//
//        ### Quick Caveat on `io.avaje.config.Config` State
//Because `Config.putAll(...)` mutates global static state, isolate tests in a dedicated fork/JVM or reset keys in `@AfterEach` if other test classes in `examplesAvajeConfig` assert on missing keys[cite: 11]. Also note that `resolveRawCharacter`, `resolveRawByte`, `resolveRawShort`, `resolveRawFloat`, `resolveRawDouble`, `resolveRawStringList`, `resolveRawStringMap`, and `resolveRawDuration` delegate to `resolveString(...)` (which falls back to `""` on `null`), so verify your `errorIfNotFound = true` expectations match how `io.avaje.config.Config.get(...)` behaves in your `avaje-config` version[cite: 11].