package external.injection.config.foavin;

import java.util.function.Supplier;

public interface ConfigValue<T> {

    T get();

    default boolean isNull() {
        return get() == null;
    }

    class Impl<T> implements ConfigValue<T> {

        private final T value;

        public Impl(T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public boolean isNull() {
            return value == null;
        }

    }

    class ImplError<T> implements ConfigValue<T> {

        private final String propertyName;

        public ImplError(String propertyName) {
            this.propertyName = propertyName;
        }

        @Override
        public T get() {
            throw new ConfigNotFoundException(propertyName);
        }

    }

    class ImplSupplier<T> implements ConfigValue<T> {

        private final Supplier<T> supplier;

        public ImplSupplier(Supplier<T> supplier) {
            this.supplier = supplier;
        }

        @Override
        public T get() {
            return supplier.get();
        }
    }

}
