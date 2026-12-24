package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;


/**
 * With wrapper values and defaults
 */
@Singleton
public class ExampleBasic7 {


    @Inject
    public ExampleBasic7(@Config(value = "bydefault_string", defaultValue = "I am a default value") String estring,
                         @Config(value = "bydefault_boolean", defaultValue = "true") Boolean eboolean,
                         @Config(value = "bydefault_char", defaultValue = "c") Character echar,
                         @Config(value = "bydefault_byte", defaultValue = "3") Byte ebyte,
                         @Config(value = "bydefault_short", defaultValue = "5") Short eshort,
                         @Config(value = "bydefault_int", defaultValue = "53") Integer eint,
                         @Config(value = "bydefault_long", defaultValue = "5533") Long elong,
                         @Config(value = "bydefault_float", defaultValue = "3.3") Float efloat,
                         @Config(value = "bydefault_double", defaultValue = "33.33") Double edouble) {
        System.out.println("ExampleBasic7 >> wrappers with default");
        System.out.println("ExampleBasic7 > bydefault_string > " + estring);
        System.out.println("ExampleBasic7 > bydefault_boolean > " + eboolean);
        System.out.println("ExampleBasic7 > bydefault_char > " + echar);
        System.out.println("ExampleBasic7 > bydefault_byte > " + ebyte);
        System.out.println("ExampleBasic7 > bydefault_short > " + eshort);
        System.out.println("ExampleBasic7 > bydefault_int > " + eint);
        System.out.println("ExampleBasic7 > bydefault_long > " + elong);
        System.out.println("ExampleBasic7 > bydefault_float > " + efloat);
        System.out.println("ExampleBasic7 > bydefault_double > " + edouble);

    }

}
