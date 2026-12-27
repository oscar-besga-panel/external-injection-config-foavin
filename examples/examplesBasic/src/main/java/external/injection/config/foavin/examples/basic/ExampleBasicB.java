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
public class ExampleBasicB {


    @Inject
    public ExampleBasicB(@Config(value = "example_nulls") String estring,
                         @Config(value = "example_nulli") int eint,
                         @Config(value = "example_nulld") Double edouble,
                         @Config(value = "example_nulls") ConfigValue<String> cvEstring,
                         @Config(value = "example_nulli") ConfigValue<Integer> cvEint,
                         @Config(value = "example_nulld") ConfigValue<Double> cvEdouble) {
        System.out.println("ExampleBasic5 >> ERROR with ConfigValue<>");
        System.out.println("ExampleBasic5 > example_nulls > " + estring + "isEmpty> " + estring.isEmpty());
        System.out.println("ExampleBasic5 > example_nulli > " + eint);
        System.out.println("ExampleBasic5 > example_nulld > " + edouble);
        System.out.println("ExampleBasic5 > example_nulls cv> " + cvEstring.get());
        System.out.println("ExampleBasic5 > example_nulli cv> " + cvEint.get());
        System.out.println("ExampleBasic5 > example_nulld cv> " + cvEdouble.get());

    }

}
