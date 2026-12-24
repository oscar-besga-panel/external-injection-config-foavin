package external.injection.config.foavin.provider.commonsConfiguration;

import external.injection.config.foavin.provider.ConfigProvider;
import org.apache.commons.configuration2.Configuration;

public class CommonsConfigurationConfigProvider implements ConfigProvider {

    private final Configuration configuration;

    public CommonsConfigurationConfigProvider(Configuration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String getRaw(String property) {
        return configuration.getString(property);
    }

}
