package external.injection.config.foavin;

import java.text.MessageFormat;

/**
 * Error thrown when a property is not found (null or empty)
 * and the configuration say to throw an error
 */
public final class ConfigNotFoundException extends RuntimeException {

    public final static String MESSAGE = "Missing required configuration property: {0}";

    private final String propertyKey;

    /**
     * Creates a new exception for the property when not found
     * @param propertyKey Name of the offending property
     */
    public ConfigNotFoundException(String propertyKey) {
        super(MessageFormat.format(MESSAGE, propertyKey));
        this.propertyKey = propertyKey;
    }

    /**
     * Creates a new exception for the property when not found
     * @param propertyKey Name of the offending property
     * @param cause Prior exception
     */
    public ConfigNotFoundException(String propertyKey, Throwable cause) {
        super(MessageFormat.format(MESSAGE, propertyKey), cause);
        this.propertyKey = propertyKey;
    }


    /**
     * Returns the name of the offending property
     * @return Name of the property
     */
    public String getPropertyKey() {
        return propertyKey;
    }

}