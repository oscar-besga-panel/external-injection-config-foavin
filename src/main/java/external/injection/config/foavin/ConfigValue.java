package external.injection.config.foavin;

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
            System.out.println("<<< EXCEPTION ADDED TO IMPL ERROR");
            this.propertyName = propertyName;
        }

        @Override
        public T get() {
            System.out.println("<<< EXCEPTION LAUNCHED IN IMPL ERROR");
            throw new ConfigNotFoundException(propertyName);
        }

    }

}
