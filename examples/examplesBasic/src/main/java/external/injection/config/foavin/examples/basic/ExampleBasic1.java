package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;


/**
 * With native values
 */
@Singleton
public class ExampleBasic1 {


    @Inject
    public ExampleBasic1(@Config("example_string") String estring,
                         @Config("example_boolean") boolean eboolean,
                         @Config("example_char") char echar,
                         @Config("example_byte") byte ebyte,
                         @Config("example_short") short eshort,
                         @Config("example_int") int eint,
                         @Config("example_long") long elong,
                         @Config("example_float") float efloat,
                         @Config("example_double") double edouble) {
        System.out.println("ExampleBasic1 >> natives");
        System.out.println("ExampleBasic1 > example_string > " + estring);
        System.out.println("ExampleBasic1 > example_boolean > " + eboolean);
        System.out.println("ExampleBasic1 > example_char > " + echar);
        System.out.println("ExampleBasic1 > example_byte > " + ebyte);
        System.out.println("ExampleBasic1 > example_short > " + eshort);
        System.out.println("ExampleBasic1 > example_int > " + eint);
        System.out.println("ExampleBasic1 > example_long > " + elong);
        System.out.println("ExampleBasic1 > example_float > " + efloat);
        System.out.println("ExampleBasic1 > example_double > " + edouble);

    }

}
