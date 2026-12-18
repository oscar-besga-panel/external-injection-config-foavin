package external.injection.config.foavin.example;

import external.injection.config.foavin.provider.ConfigProvider;
import external.injection.config.foavin.provider.DefaultSystemAndEnvConfigProvider;
import external.injection.config.foavin.provider.OnChangeHelper;
import jakarta.inject.Singleton;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class ExampleConfigurarionProvider extends OnChangeHelper implements ConfigProvider {

    private final static Map<String, String> VALUES = new HashMap<>();

    static {
        VALUES.put("EXAMPLE_VALUE","example value from provider");
        VALUES.put("EXAMPLE_BYTE","15");
        VALUES.put("EXAMPLE_CHAR","a");
        VALUES.put("EXAMPLE_SHORT","1");
        VALUES.put("EXAMPLE_INT","3");
        VALUES.put("EXAMPLE_LONG","42");
        VALUES.put("EXAMPLE_FLOAT","3.14");
        VALUES.put("EXAMPLE_DOUBLE","3.1416");
//        VALUES.put("EXAMPLE_VALUE3","example value from provider 3");
        VALUES.put("EXAMPLE_VALUE4","example value from provider 4");

    }


    @Override
    public String getRaw(String property) {
        String tmp =  VALUES.get(property);
//        System.out.println(MessageFormat.format("ExampleConfigurarionProvider getRaw property {0} value {1}",
//                property, tmp));
        return tmp != null ? tmp : DefaultSystemAndEnvConfigProvider.INSTANCE.getRaw(property);
    }

    public void changeValue(String property, String value) {
        VALUES.put(property, value);
        onChange();
    }
}
