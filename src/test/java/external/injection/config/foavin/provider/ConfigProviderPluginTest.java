package external.injection.config.foavin.provider;

import external.injection.config.foavin.provider.providers.DefaultSystemAndEnvConfigProvider;
import io.avaje.inject.BeanScopeBuilder;
import io.avaje.inject.test.InjectTest;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@InjectTest
class ConfigProviderPluginTest {

    @Test
    void providesReturnsConfigProviderType() {
        ConfigProviderPlugin plugin = new ConfigProviderPlugin();
        Type[] provided = plugin.provides();

        assertArrayEquals(new Type[]{ConfigProvider.class}, provided);
    }

    @Test
    void applyRegistersDefaultSystemAndEnvConfigProvider() {
        ConfigProviderPlugin plugin = new ConfigProviderPlugin();

        AtomicReference<Type> registeredType = new AtomicReference<>();
        AtomicReference<Object> registeredSupplier = new AtomicReference<>();

        BeanScopeBuilder builderProxy = (BeanScopeBuilder) Proxy.newProxyInstance(
                BeanScopeBuilder.class.getClassLoader(),
                new Class<?>[]{BeanScopeBuilder.class},
                (proxy, method, args) -> {
                    if ("provideDefault".equals(method.getName()) && args != null && args.length == 2) {
                        registeredType.set((Type) args[0]);
                        registeredSupplier.set(args[1]);
                        return proxy;
                    }
                    throw new UnsupportedOperationException("Unexpected call: " + method.getName());
                }
        );

        plugin.apply(builderProxy);

        assertEquals(ConfigProvider.class, registeredType.get());
        assertSame(DefaultSystemAndEnvConfigProvider.SUPPLIER, registeredSupplier.get());
    }
}