package external.injection.config.foavin.provider;

import java.util.function.Supplier;

public final class DefaultSystemAndEnvConfigProvider implements ConfigProvider {

    public static final DefaultSystemAndEnvConfigProvider INSTANCE = new DefaultSystemAndEnvConfigProvider();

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
