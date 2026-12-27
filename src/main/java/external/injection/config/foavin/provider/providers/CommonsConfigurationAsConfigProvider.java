package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.provider.ConfigProvider;
import org.apache.commons.configuration2.Configuration;
import org.jspecify.annotations.Nullable;

/**
 * Provider adapted for Commons Config 2 and org.apache.commons.configuration2.Configuration
 * CAUTION! For this to work, you must include 'org.apache.commons:commons-configuration2' in your classpath (here is compile only)
 *
 * It's a basic class for now
 */
public class CommonsConfigurationAsConfigProvider implements ConfigProvider {

    private final Configuration configuration;

    public CommonsConfigurationAsConfigProvider(Configuration configuration) {
        this.configuration = configuration;
    }

    @Override
    @Nullable
    public String getRaw(String property) {
        return configuration.getString(property);
    }

    //TODO

}
