package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * With wrapper values
 */
@Singleton
public class ExampleBasic2 {



    @Inject
    public ExampleBasic2(@Config("example_string") String estring,
                         @Config("example_boolean") Boolean eboolean,
                         @Config("example_char") Character echar,
                         @Config("example_byte") Byte ebyte,
                         @Config("example_short") Short eshort,
                         @Config("example_int") Integer eint,
                         @Config("example_long") Long elong,
                         @Config("example_float") Float efloat,
                         @Config("example_double") Double edouble) {
        System.out.println("ExampleBasic2 >> wrappers");
        System.out.println("ExampleBasic2 > example_string > " + estring);
        System.out.println("ExampleBasic2 > example_boolean > " + eboolean);
        System.out.println("ExampleBasic2 > example_char > " + echar);
        System.out.println("ExampleBasic2 > example_byte > " + ebyte);
        System.out.println("ExampleBasic2 > example_short > " + eshort);
        System.out.println("ExampleBasic2 > example_int > " + eint);
        System.out.println("ExampleBasic2 > example_long > " + elong);
        System.out.println("ExampleBasic2 > example_float > " + efloat);
        System.out.println("ExampleBasic2 > example_double > " + edouble);

    }

}
