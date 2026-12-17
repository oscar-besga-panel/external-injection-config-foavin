package external.injection.config.foavin.example;

import external.injection.config.foavin.provider.ConfigProvider;
import external.injection.config.foavin.provider.DefaultSystemAndEnvConfigProvider;
import jakarta.inject.Singleton;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class ExampleConfigurarionProvider implements ConfigProvider {

    private final static Map<String, String> VALUES = new HashMap<>();

    static {
        VALUES.put("EXAMPLE_VALUE","example value from provider");
        VALUES.put("EXAMPLE_VALUE3","example value from provider 3");
    }

    @Override
    public String getRaw(String property) {
        String tmp =  VALUES.get(property);
        System.out.println(MessageFormat.format("ExampleConfigurarionProvider getRaw property {0} value {1}",
                property, tmp));
        return tmp != null ? tmp : DefaultSystemAndEnvConfigProvider.INSTANCE.getRaw(property);
    }
}
