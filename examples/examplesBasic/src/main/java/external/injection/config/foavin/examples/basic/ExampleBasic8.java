package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;


/**
 * With wrapper values and defaults
 */
@Singleton
public class ExampleBasic8 {


    @Inject
    public ExampleBasic8(@Config(value = "bydefault_string", defaultValue = "I am a default value") ConfigValue<String> estring,
                         @Config(value = "bydefault_boolean", defaultValue = "true") ConfigValue<Boolean> eboolean,
                         @Config(value = "bydefault_char", defaultValue = "c") ConfigValue<Character> echar,
                         @Config(value = "bydefault_byte", defaultValue = "3") ConfigValue<Byte> ebyte,
                         @Config(value = "bydefault_short", defaultValue = "5") ConfigValue<Short> eshort,
                         @Config(value = "bydefault_int", defaultValue = "53") ConfigValue<Integer> eint,
                         @Config(value = "bydefault_long", defaultValue = "5533") ConfigValue<Long> elong,
                         @Config(value = "bydefault_float", defaultValue = "3.3") ConfigValue<Float> efloat,
                         @Config(value = "bydefault_double", defaultValue = "33.33") ConfigValue<Double> edouble) {
        System.out.println("ExampleBasic8 >> ConfigValue<> with default");
        System.out.println("ExampleBasic8 > bydefault_string > " + estring.get());
        System.out.println("ExampleBasic8 > bydefault_boolean > " + eboolean.get());
        System.out.println("ExampleBasic8 > bydefault_char > " + echar.get());
        System.out.println("ExampleBasic8 > bydefault_byte > " + ebyte.get());
        System.out.println("ExampleBasic8 > bydefault_short > " + eshort.get());
        System.out.println("ExampleBasic8 > bydefault_int > " + eint.get());
        System.out.println("ExampleBasic8 > bydefault_long > " + elong.get());
        System.out.println("ExampleBasic8 > bydefault_float > " + efloat.get());
        System.out.println("ExampleBasic8 > bydefault_double > " + edouble.get());

    }

}
