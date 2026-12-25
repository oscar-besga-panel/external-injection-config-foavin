package external.injection.config.foavin.provider.commonsConfiguration;

import external.injection.config.foavin.provider.ConfigProvider;
import org.apache.commons.configuration2.Configuration;

public class CommonsConfigurationAsConfigProvider implements ConfigProvider {

    private final Configuration configuration;

    public CommonsConfigurationAsConfigProvider(Configuration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String getRaw(String property) {
        return configuration.getString(property);
    }

    //TODO

}
