package external.injection.config.foavin.processor;

import java.util.Objects;

class SpecKey {

    private final String propertyKey;
    private final String defaultValue;
    private final boolean errorIfNotFound;
    private final String returnType;

    SpecKey(String propertyKey, String defaultValue, boolean errorIfNotFound, String returnType) {
        this.propertyKey = propertyKey;
        this.defaultValue = defaultValue;
        this.errorIfNotFound = errorIfNotFound;
        this.returnType = returnType;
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SpecKey specKey = (SpecKey) o;
        return errorIfNotFound == specKey.errorIfNotFound && Objects.equals(propertyKey, specKey.propertyKey) && Objects.equals(defaultValue, specKey.defaultValue) && Objects.equals(returnType, specKey.returnType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(propertyKey, defaultValue, errorIfNotFound, returnType);
    }

    @Override
    public String toString() {
        return "SpecKey{" +
                "propertyKey='" + propertyKey + '\'' +
                ", defaultValue='" + defaultValue + '\'' +
                ", errorIfNotFound=" + errorIfNotFound +
                ", returnType='" + returnType + '\'' +
                '}';
    }

}
