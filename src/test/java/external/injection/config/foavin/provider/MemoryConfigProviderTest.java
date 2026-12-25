package external.injection.config.foavin.provider;

import external.injection.config.foavin.provider.providers.MemoryConfigProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class MemoryConfigProviderTest {

    private final AtomicInteger changeEvents = new AtomicInteger(0);
    private MemoryConfigProvider provider;

    @BeforeEach
    void setUp() {
        changeEvents.set(0);
        provider = new MemoryConfigProvider() {
            public void changeEvent() {
                changeEvents.incrementAndGet();
            }
        };
    }

    @Test
    void checkData() {
        provider.put("hello","world");
        assertEquals("world", provider.getRaw("hello"));
        assertNull(provider.getRaw("hi"));
        assertEquals(1, changeEvents.get());
    }

    @Test
    void checkManyData() {
        provider.putAll(Map.of("hello","world", "name", "Jonh", "number", "3"));
        assertEquals("world", provider.getRaw("hello"));
        assertEquals("Jonh", provider.getRaw("name"));
        assertEquals(3, provider.resolveInteger("number","1", false));
        assertNull(provider.getRaw("hi"));
        assertEquals(1, changeEvents.get());
    }

}
