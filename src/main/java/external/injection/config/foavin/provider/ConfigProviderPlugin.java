package external.injection.config.foavin.provider;

import external.injection.config.foavin.provider.providers.DefaultSystemAndEnvConfigProvider;
import io.avaje.inject.BeanScopeBuilder;
import io.avaje.inject.spi.InjectPlugin;
import io.avaje.inject.spi.PluginProvides;

import java.lang.reflect.Type;

/**
 * Plugin to inject the Config provider
 * The default is the DefaultSystemAndEnvConfigProvider
 */
@PluginProvides({ConfigProvider.class})
public final class ConfigProviderPlugin implements InjectPlugin {

    //this is called at runtime to tell avaje beanscope what bean classes this plugin provides
    @Override
    public Type[] provides() {
        return new Type[]{ConfigProvider.class};
    }

    // this is called at runtime before any beans are wired
    @Override
    public void apply(BeanScopeBuilder builder) {
        //you can access the scope's wiring properties to help configure your plugin
        builder.provideDefault(ConfigProvider.class, DefaultSystemAndEnvConfigProvider.SUPPLIER);
    }

}
