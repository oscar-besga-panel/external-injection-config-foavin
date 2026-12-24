package external.injection.config.foavin.examples.random;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigNotFoundException;
import external.injection.config.foavin.ConfigValue;
import external.injection.config.foavin.provider.ConfigProvider;
import io.avaje.inject.BeanScope;
import jakarta.inject.Singleton;

@Singleton
public class Example05 {

    public static void main(String[] args) {
        BeanScope scope = BeanScope.builder().
                shutdownHook(true).
                build();
        ConfigProvider provider = scope.get(ConfigProvider.class);
        String y1 = provider.resolveString("SHELL");
        String y2 = provider.resolveString("SHELL", "no shell");
        String y3 = provider.resolveString("SHELL", true);
        String y4 = provider.resolveString("do_not_find");
        String y5 = provider.resolveString("do_not_find", "do_not_find_default");
        try {
            String y6 = provider.resolveString("do_not_find", true);
        } catch (ConfigNotFoundException cnfe) {
            System.currentTimeMillis();
        }
        System.out.println("Byeee 1");
    }

    public Example05(@Config("SHELL") String shell,
                     @Config("EXAMPLE_VALUE") ConfigValue<String> exampleValue,
                     @Config("EXAMPLE_CHAR") char aaa,
                     @Config("EXAMPLE_BYTE") byte mybyte,
                     @Config("EXAMPLE_SHORT") short one,
                     @Config("EXAMPLE_INT") int three,
                     @Config("EXAMPLE_LONG") Long fortyTwo,
                     @Config("EXAMPLE_FLOAT") float piif,
                     @Config("EXAMPLE_DOUBLE") Double pii) {
        System.out.println("Example01 > SHELL > " + shell);
        System.out.println("Example01 > EXAMPLE_VALUE > " + exampleValue.get());
        System.out.println("Example01 > EXAMPLE_CHAR > " + aaa);
        System.out.println("Example01 > EXAMPLE_BYTE > " + mybyte);
        System.out.println("Example01 > EXAMPLE_SHORT > " + one);
        System.out.println("Example01 > EXAMPLE_INT > " + three);
        System.out.println("Example01 > EXAMPLE_LONG > " + fortyTwo);
        System.out.println("Example01 > EXAMPLE_FLOAT > " + piif);
        System.out.println("Example01 > EXAMPLE_DOUBLE > " + pii);
    }

}
