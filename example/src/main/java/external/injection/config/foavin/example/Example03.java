package external.injection.config.foavin.example;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.BeanScope;
import io.avaje.inject.Lazy;
import jakarta.inject.Singleton;

import java.util.concurrent.atomic.AtomicReference;

@Singleton
public class Example03 {

    public static void main(String[] args) {
        BeanScope scope = BeanScope.builder().
                shutdownHook(true).
                build();
        Example03 example03 = scope.get(Example03.class);
        System.out.println("Example03 > EXAMPLE_VALUE3 > " + example03.exampleValue3.get());
        System.out.println("Byeee 3");
    }

    private ConfigValue<String> exampleValue3;
//    private AtomicReference<String> exampleValue3 = new AtomicReference<>();

    public Example03(@Config("SHELL") ConfigValue<String> shell,
                     @Config(value = "EXAMPLE_VALUE3", errorIfNotFound = true) ConfigValue<String> exampleValue3) {
//                     @Config(value = "EXAMPLE_VALUE3", errorIfNotFound = true) String exampleValue3String) {
        System.out.println("Example03 > SHELL > " + shell.get());
         this.exampleValue3 = exampleValue3;
//        this.exampleValue3.set(exampleValue3String);
        //System.out.println("Example03 > EXAMPLE_VALUE3 > " + exampleValue3.get());
    }

}
