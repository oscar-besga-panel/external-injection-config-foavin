package external.injection.config.foavin.examples.avajeConfig;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;
import external.injection.config.foavin.provider.ConfigProvider;
import external.injection.config.foavin.provider.providers.AvajeConfigAsConfigProvider;
import io.avaje.inject.BeanScope;
import jakarta.inject.Singleton;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class ExampleBasicAvajeConfig {

    public static final Map<String, String> EXAMPLES;

    static {
        Map<String, String> data = new HashMap<>();
        data.put("example_string","hello world");
        data.put("example_boolean","false");
        data.put("example_char","a");
        data.put("example_byte","2");
        data.put("example_short","4");
        data.put("example_int","42");
        data.put("example_long","4422");
        data.put("example_float","3.14");
        data.put("example_double","6.28");
        data.put("example_list","a,b,c");
        data.put("example_map","a=1,b=2,c=3");
        data.put("example_duration","PT5S");
        EXAMPLES = Collections.unmodifiableMap(data);
    }

    static BeanScope scope;

    public static void main(String[] args) {
        try {
            io.avaje.config.Config.putAll(EXAMPLES);
            scope = BeanScope.builder().
                    //bean(ConfigProvider.class, new AvajeConfigAsConfigProvider()).
                            bean(ConfigProvider.class, p -> EXAMPLES.get(p)).
                    build();
            System.out.println("Scope created!");
            realSleep();
            System.out.println("Byeee example avaje config");
            System.exit(0);
        } catch (Exception e) {
            System.out.println("HORREUR ! SHOULDN'T BE HERE");
            e.printStackTrace();
            System.exit(1);
        }
    }

    static void realSleep() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            // Zzzzz
        }
    }

    ExampleBasicAvajeConfig(@Config("example_string") String exampleString,
                            @Config(value = "datasource.db.username", defaultValue = "error") String dbUserName,
                            @Config("example_boolean") boolean exampleBoolean,
                            @Config(value = "example_floating", defaultValue = "42.42") float exampleFloat,
                            @Config(value = "example_error", errorIfNotFound = true) ConfigValue<String> exampleError,
                            @Config(value = "example_error3") String exampleError3) {
        System.out.println("ExampleBasicAvajeConfig > example_string > " + exampleString);
        System.out.println("ExampleBasicAvajeConfig > dbUserName > " + dbUserName); // This is form application.yaml
        System.out.println("ExampleBasicAvajeConfig > example_boolean > " + exampleBoolean);
        System.out.println("ExampleBasicAvajeConfig > example_floating > " + exampleFloat); // This is default
        System.out.println("ExampleBasicAvajeConfig > exampleError3 is null > " + exampleError3); // This is null

        try {
            exampleError.get();
        } catch (ConfigNotFoundException cfe) {
            System.out.println("ExampleBasicAvajeConfig > example_error > " + cfe.getMessage()); // Not found, what we expected
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



}
