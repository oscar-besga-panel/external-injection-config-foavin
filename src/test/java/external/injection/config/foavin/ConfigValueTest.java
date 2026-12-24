package external.injection.config.foavin;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigValueTest {

    @Test
    public void configValueSupplier() {
        final AtomicReference<String> insideValue = new AtomicReference<>("Hello world");
        final AtomicBoolean called = new AtomicBoolean(false);
        ConfigValue<String> configValue = new ConfigValue<>(() -> {
            called.set(true);
            return insideValue.get();
        });
        assertEquals("Hello world", configValue.get());
        assertTrue(called.get());
        insideValue.set("Hi world");
        assertEquals("Hi world", configValue.get());
    }

}
