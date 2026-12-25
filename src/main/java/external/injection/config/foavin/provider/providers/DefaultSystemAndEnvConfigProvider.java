package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.provider.ConfigProvider;

import java.util.function.Supplier;

/**
 * Default provider for the plugin
 * Implements config provider
 *
 * Looks if the property is in the system properties.
 * If null, looks into de system environment variables
 * If null again, returns null (can launch ConfigNotFoundExcepcion if configured)
 */
public final class DefaultSystemAndEnvConfigProvider implements ConfigProvider {

    // Default and unique instance
    public static final DefaultSystemAndEnvConfigProvider INSTANCE = new DefaultSystemAndEnvConfigProvider();

    // Default supplier for instance
    public static final Supplier<DefaultSystemAndEnvConfigProvider> SUPPLIER = () -> INSTANCE;

    private DefaultSystemAndEnvConfigProvider() { }

    @Override
    public String getRaw(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp;
        }
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isBlank()) {
            return envVal;
        }
        return null;
    }

}
