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
public class ExampleBasic9 {


    private final ConfigValue<String> estring;

    @Inject
    public ExampleBasic9(@Config(value = "changed_string", defaultValue = "I am a default value") ConfigValue<String> estring) {
        this.estring = estring;
        System.out.println("ExampleBasic9 >> ConfigValue<> with default");
        System.out.println("ExampleBasic9 > changed_string > " + this.estring.get());
    }

    public void shoutEstring() {
        System.out.println("ExampleBasic9 > shoutEstring >  changed_string > " + estring.get());
    }

}
