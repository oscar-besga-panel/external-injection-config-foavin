package external.injection.config.foavin.examples.webserver;

import external.injection.config.foavin.examples.webserver.mb.model.Xkeyvalues;
import external.injection.config.foavin.provider.ConfigProvider;
import external.injection.config.foavin.provider.PropertiesConfigProvider;
import io.avaje.inject.Bean;
import io.avaje.inject.BeanScope;
import io.avaje.inject.Factory;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Jsonb;
import jakarta.inject.Inject;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;


@Factory
@Json.Import({
        Xkeyvalues.class,
})
public class ExampleWebserverFactory {


    private final String propertiesFilePath;

    /**
     * This method is only provided to the inject system so it doesn't throw error
     * Do not use
     * Create a factory with the file path and pass to the scope builder
     */
    @Inject
    ExampleWebserverFactory() {
        throw new IllegalStateException("Do not use this");
    }

    ExampleWebserverFactory(String propertiesFilePath) {
        System.out.println("factory with propertiesFilePath " + propertiesFilePath);
        this.propertiesFilePath = propertiesFilePath;
    }

    @Bean
    public ConfigProvider configProvider() {
        System.out.println("ConfigProvider provided with properties from " + propertiesFilePath);
        return PropertiesConfigProvider.fromFile(propertiesFilePath);
    }

    @Bean
    public Jsonb jsonb() {
        System.out.println("Json builder provided");
        return Jsonb.builder().build();
    }


}
