package external.injection.config.foavin.example;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.BeanScope;
import jakarta.inject.Singleton;

@Singleton
public class Example01 {

    public static void main(String[] args) {
        BeanScope scope = BeanScope.builder().
                shutdownHook(true).
                build();
        System.out.println("Byeee 1");
    }

    public Example01(@Config("SHELL") ConfigValue<String> shell,
                     @Config("EXAMPLE_VALUE") ConfigValue<String> exampleValue) {
        System.out.println("Example01 > SHELL > " + shell.get());
        System.out.println("Example01 > EXAMPLE_VALUE > " + exampleValue.get());
    }

}
