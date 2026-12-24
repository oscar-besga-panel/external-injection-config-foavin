package external.injection.config.foavin.provider.avajeConfig;

import external.injection.config.foavin.provider.ConfigProvider;
import io.avaje.config.Config;

public class AvajeConfigConfigProvider implements ConfigProvider {

    public AvajeConfigConfigProvider() {
        Config.onChange(event -> this.changeEvent());
    }

    @Override
    public String getRaw(String property) {
        return Config.get(property);
    }

}
