package external.injection.config.foavin.examples.random;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.BeanScope;
import jakarta.inject.Singleton;

@Singleton
public class Example02 {

    public static void main(String[] args) {
        BeanScope scope = BeanScope.builder().
                shutdownHook(true).
                build();
        System.out.println("Byeee 2");
    }

    public Example02(@Config("SHELL") ConfigValue<String> shell,
                     @Config(value = "EXAMPLE_VALUE2", defaultValue = "defaultValue for example value") ConfigValue<String> exampleValue2) {
        System.out.println("Example02 > SHELL > " + shell.get());
        System.out.println("Example02 > EXAMPLE_VALUE2 > " + exampleValue2.get());
    }

}
