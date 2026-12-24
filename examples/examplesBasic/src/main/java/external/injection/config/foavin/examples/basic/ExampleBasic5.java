package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.Lazy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * With en erroneous string value in config value
 */
@Singleton
@Lazy
public class ExampleBasic5 {


    @Inject
    public ExampleBasic5(@Config(value = "example_error5", errorIfNotFound = true) ConfigValue<String> estring) {
        System.out.println("ExampleBasic5 >> ERROR with ConfigValue<>");
        // Code won't print here
        System.out.println("ExampleBasic5 > example_string > " + estring.get());
    }

}
