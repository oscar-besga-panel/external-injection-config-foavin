package external.injection.config.foavin.processor;

import java.util.Objects;

/**
 * Utility POJO for ConfigFactoryProcessor, like a record
 */
final class SpecKey {

    private final String propertyKey;
    private final String defaultValue;
    private final boolean errorIfNotFound;
    private final String returnType;
    private final boolean wrapped;

    SpecKey(String propertyKey, String defaultValue, boolean errorIfNotFound, String returnType, boolean wrapped) {
        this.propertyKey = propertyKey;
        this.defaultValue = defaultValue;
        this.errorIfNotFound = errorIfNotFound;
        this.returnType = returnType;
        this.wrapped = wrapped;
    }

    String propertyKey() {
        return propertyKey;
    }

    String defaultValue() {
        return defaultValue;
    }

    boolean errorIfNotFound() {
        return errorIfNotFound;
    }

    String returnType() {
        return returnType;
    }

    boolean wrapped() {
        return wrapped;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SpecKey)) return false;
        SpecKey specKey = (SpecKey) o;
        return errorIfNotFound == specKey.errorIfNotFound
                && wrapped == specKey.wrapped
                && Objects.equals(propertyKey, specKey.propertyKey)
                && Objects.equals(defaultValue, specKey.defaultValue)
                && Objects.equals(returnType, specKey.returnType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(propertyKey, defaultValue, errorIfNotFound, returnType, wrapped);
    }

    @Override
    public String toString() {
        return "SpecKey{" +
                "propertyKey='" + propertyKey + '\'' +
                ", defaultValue='" + defaultValue + '\'' +
                ", errorIfNotFound=" + errorIfNotFound +
                ", returnType='" + returnType + '\'' +
                ", wrapped='" + wrapped + '\'' +
                '}';
    }

}
