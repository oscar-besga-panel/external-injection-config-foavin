package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.Lazy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * With en erroneous string value
 */
@Singleton
@Lazy
public class ExampleBasic4 {


    /*
     *

     * WHY THIS DOESN'T WORK WITH THE ExampleBasicMain CLASS
     * Bean-level @Lazy defers construction, not factory registration:
     * BeanScope.builder().build() still registers ExampleBasic4 (and its generated factory/provider),
     * and only runs the constructor when it is required.
     * But the code
     * ` @Config(value = "example_error4", errorIfNotFound = true) String estring `
     * is resolved in refistration time, so the exception is launched

    @Inject
    public ExampleBasic4(@Config(value = "example_error4", errorIfNotFound = true) String estring) {
        // Code won't reach here
        System.out.println("ExampleBasic4 >> ERROR with string");
        System.out.println("ExampleBasic4 > example_string > " + estring);
    }

     */


}
