package external.injection.config.foavin.example;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.BeanScope;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class Example04 {

    public static void main(String[] args) {
        BeanScope scope = BeanScope.builder().
                shutdownHook(true).
                build();
        final Example04 example04 = scope.get(Example04.class);
        example04.sout();
        scope.get(ExampleConfigurarionProvider.class).addListener(() -> {
            example04.sout();
        });
        scope.get(ExampleConfigurarionProvider.class).changeValue("EXAMPLE_VALUE4", "NEW! example value from provider 4");
        scope.get(ExampleConfigurarionProvider.class).changeValue("EXAMPLE_LONG", "43");

        System.out.println("Byeee 4");
    }

    @Inject @Config("SHELL")
    String shell;
    @Inject @Config("EXAMPLE_VALUE4")
    ConfigValue<String> exampleValue;
    @Inject @Config("EXAMPLE_LONG")
    long fortyTwo;


    public Example04() {
        System.out.println("X");
    }

    public void sout() {
        System.out.println("Example04 > SHELL > " + shell);
        System.out.println("Example04 > EXAMPLE_VALUE > " + exampleValue.get());
        System.out.println("Example04 > EXAMPLE_LONG > " + fortyTwo);
    }

}
