package external.injection.config.foavin;

import java.text.MessageFormat;

public class ConfigNotFoundException extends RuntimeException {

    public final static String MESSAGE = "Missing required configuration property: {0}";

    private final String propertyKey;

    public ConfigNotFoundException(String propertyKey) {
        super(MessageFormat.format(MESSAGE, propertyKey));
        this.propertyKey = propertyKey;
    }

    public String getPropertyKey() {
        return propertyKey;
    }

}