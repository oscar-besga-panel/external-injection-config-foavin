package external.injection.config.foavin;

import java.util.function.Supplier;

/**
 * Basic class that holds a value of a property with a supplier
 * Holds the supplier of the value, but it is not executed until the value is accessed.
 * Every time is accessed, it is executed
 * @param <T> Type of the value
 */
public final class ConfigValue<T> {

    private final Supplier<T> supplier;

    /**
     * Creates a new ConfigValue
     * @param supplier Supplier of T configuration
     */
    public ConfigValue(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    /**
     * Return the value
     * @return value of type T
     */
    public T get() {
        return supplier.get();
    }


}
