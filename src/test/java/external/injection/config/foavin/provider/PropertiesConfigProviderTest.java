package external.injection.config.foavin.provider;

import external.injection.config.foavin.provider.providers.PropertiesConfigProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PropertiesConfigProviderTest {

    private PropertiesConfigProvider provider;

    @BeforeEach
    void setUp() {
        Properties properties = new Properties();
        properties.putAll(Map.of("hello","world", "name", "Jonh", "number", "3"));
        provider = new PropertiesConfigProvider(properties);
    }


    @Test
    void checkManyData() {
        assertEquals("world", provider.getRaw("hello"));
        assertEquals("Jonh", provider.getRaw("name"));
        assertEquals(3, provider.resolveInteger("number","1", false));
        assertNull(provider.getRaw("hi"));
    }

}
