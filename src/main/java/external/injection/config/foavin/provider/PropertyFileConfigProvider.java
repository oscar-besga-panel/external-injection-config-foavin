package external.injection.config.foavin.provider;

import java.util.Properties;

public class PropertyFileConfigProvider implements ConfigProvider {

    private final Properties properties;


    public PropertyFileConfigProvider(Properties properties) {
        this.properties = properties;
    }

    @Override
    public String getRaw(String property) {
        return properties.getProperty(property);
    }

}
