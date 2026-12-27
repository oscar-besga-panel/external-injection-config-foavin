package external.injection.config.foavin.examples.basic;

import external.injection.config.foavin.ConfigNotFoundException;
import io.avaje.inject.BeanScope;

public class ExampleBasicMain {

    static BeanScope scope;

    public static void main(String[] args) {
        try {
            scope = BeanScope.builder(). build();
            System.out.println("Scope created!");
            try {
                scope.get(ExampleBasic5.class);
            } catch (ConfigNotFoundException cnfe) {
                System.out.println("Example 5 gave error with ConfigValue for key : " + cnfe.getPropertyKey());
            }
            realSleep();
            scope.get(ExampleBasicConfigurationProvider.class).addListener(() -> scope.get(ExampleBasic9.class).shoutEstring());
            scope.get(ExampleBasicConfigurationProvider.class).put("changed_string","this value has changed");
            realSleep();
//            scope.get(String.class,"myconfigisbaaasd");
            scope.get(ExampleBasicB.class);
            System.out.println("Byeee examples");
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

    private ExampleBasicMain() { }
}
