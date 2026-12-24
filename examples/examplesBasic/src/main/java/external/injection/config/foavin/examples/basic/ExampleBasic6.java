package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;


/**
 * With native values and defaults
 */
@Singleton
public class ExampleBasic6 {


    @Inject
    public ExampleBasic6(@Config(value = "bydefault_string", defaultValue = "I am a default value") String estring,
                         @Config(value = "bydefault_boolean", defaultValue = "true") boolean eboolean,
                         @Config(value = "bydefault_char", defaultValue = "c") char echar,
                         @Config(value = "bydefault_byte", defaultValue = "3") byte ebyte,
                         @Config(value = "bydefault_short", defaultValue = "5") short eshort,
                         @Config(value = "bydefault_int", defaultValue = "53") int eint,
                         @Config(value = "bydefault_long", defaultValue = "5533") long elong,
                         @Config(value = "bydefault_float", defaultValue = "3.3") float efloat,
                         @Config(value = "bydefault_double", defaultValue = "33.33") double edouble) {
        System.out.println("ExampleBasic6 >> natives with default");
        System.out.println("ExampleBasic6 > bydefault_string > " + estring);
        System.out.println("ExampleBasic6 > bydefault_boolean > " + eboolean);
        System.out.println("ExampleBasic6 > bydefault_char > " + echar);
        System.out.println("ExampleBasic6 > bydefault_byte > " + ebyte);
        System.out.println("ExampleBasic6 > bydefault_short > " + eshort);
        System.out.println("ExampleBasic6 > bydefault_int > " + eint);
        System.out.println("ExampleBasic6 > bydefault_long > " + elong);
        System.out.println("ExampleBasic6 > bydefault_float > " + efloat);
        System.out.println("ExampleBasic6 > bydefault_double > " + edouble);

    }

}
