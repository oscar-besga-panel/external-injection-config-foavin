package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.provider.ConfigProvider;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Example of Config provider
 * Uses a properties object to give values
 */
public class PropertiesConfigProvider implements ConfigProvider {

    private final Properties properties;


    public static PropertiesConfigProvider fromFile(String propertiesFilePath) {
        try {
            Properties properties = new Properties();
            properties.load(new FileInputStream(propertiesFilePath));
            return new PropertiesConfigProvider(properties);
        } catch (IOException e) {
            throw new IllegalStateException("Error while creating PropertiesConfigProvider with path " + propertiesFilePath, e);
        }
    }

    public static PropertiesConfigProvider fromFile(File propertiesFile) {
        try {
            Properties properties = new Properties();
            properties.load(new FileInputStream(propertiesFile));
            return new PropertiesConfigProvider(properties);
        } catch (IOException e) {
            throw new IllegalStateException("Error while creating PropertiesConfigProvider with path " + propertiesFile, e);
        }
    }


    public PropertiesConfigProvider(Properties properties) {
        this.properties = properties;
    }

    @Override
    @Nullable
    public String getRaw(String property) {
        return properties.getProperty(property);
    }

}
