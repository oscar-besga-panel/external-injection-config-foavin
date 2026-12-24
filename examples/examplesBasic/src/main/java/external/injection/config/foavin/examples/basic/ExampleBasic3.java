package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * With ConfigValue values
 */
@Singleton
public class ExampleBasic3 {



    @Inject
    public ExampleBasic3(@Config("example_string") ConfigValue<String> estring,
                         @Config("example_boolean") ConfigValue<Boolean> eboolean,
                         @Config("example_char") ConfigValue<Character> echar,
                         @Config("example_byte") ConfigValue<Byte> ebyte,
                         @Config("example_short") ConfigValue<Short> eshort,
                         @Config("example_int") ConfigValue<Integer> eint,
                         @Config("example_long") ConfigValue<Long> elong,
                         @Config("example_float") ConfigValue<Float> efloat,
                         @Config("example_double") ConfigValue<Double> edouble) {
        System.out.println("ExampleBasic3 >> ConfigValue<>");
        System.out.println("ExampleBasic3 > example_string > " + estring.get());
        System.out.println("ExampleBasic3 > example_boolean > " + eboolean.get());
        System.out.println("ExampleBasic3 > example_char > " + echar.get());
        System.out.println("ExampleBasic3 > example_byte > " + ebyte.get());
        System.out.println("ExampleBasic3 > example_short > " + eshort.get());
        System.out.println("ExampleBasic3 > example_int > " + eint.get());
        System.out.println("ExampleBasic3 > example_long > " + elong.get());
        System.out.println("ExampleBasic3 > example_float > " + efloat.get());
        System.out.println("ExampleBasic3 > example_double > " + edouble.get());

    }

}
