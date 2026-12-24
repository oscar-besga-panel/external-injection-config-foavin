package external.injection.config.foavin.examples.basic;


import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Advanced types
 */
@Singleton
public class ExampleBasicA {


    @Inject
    public ExampleBasicA(@Config(value = "example_list") List<String> stringList,
                         @Config(value = "example_list") ConfigValue<List<String>> valueStringList,
                         @Config(value = "example_map") Map<String,String> stringMap,
                         @Config(value = "example_map") ConfigValue<Map<String,String>> valueStringMap,
                         @Config(value = "example_duration") Duration duration,
                         @Config(value = "example_duration") ConfigValue<Duration> valueDuration) {
        System.out.println("ExampleBasicA >> Advanced types");
        System.out.println("ExampleBasicA > example_list > " + stringList);
        System.out.println("ExampleBasicA > value example_list > " + valueStringList.get());
        System.out.println("ExampleBasicA > example_map > " + stringMap);
        System.out.println("ExampleBasicA > value example_map > " + valueStringMap.get());
        System.out.println("ExampleBasicA > example_duration > " + duration);
        System.out.println("ExampleBasicA > value example_duration > " + valueDuration.get());
    }


}
