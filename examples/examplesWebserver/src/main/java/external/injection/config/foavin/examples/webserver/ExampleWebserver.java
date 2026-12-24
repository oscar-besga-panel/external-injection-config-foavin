package external.injection.config.foavin.examples.webserver;


import external.injection.config.foavin.provider.ConfigProvider;
import io.avaje.inject.BeanScope;

//@Factory
//@Json.Import({
//        Xkeyvalues.class,
//})
public class ExampleWebserver {

    public static final String DEFAULT_PROPERTIES_FILE_PATH = "./src/main/resources/webserver.properties";

    private static BeanScope SCOPE;

    public static void main(String[] args) {
        String currentPropertiesFilePath = DEFAULT_PROPERTIES_FILE_PATH;
        if (args.length == 1) {
            currentPropertiesFilePath = args[0];
        }
        System.out.println("Init exampleWebserver with currentPropertiesFilePath: " + currentPropertiesFilePath);
        ExampleWebserverFactory exampleWebserverFactory = new ExampleWebserverFactory(currentPropertiesFilePath);
        System.out.println("Creating scope");
        SCOPE = BeanScope.builder().
                bean(ExampleWebserverFactory.class, exampleWebserverFactory).
                shutdownHook(true).
                build();
        SCOPE.get(ExampleWebserverFactory.class);
        String host = SCOPE.get(ConfigProvider.class).resolveString("host", true);
        int port = SCOPE.get(ConfigProvider.class).resolveInteger("port", true);

        System.out.println("Server started on: " + host  + ":" + port);
    }

    static void realSleepAndExit() {
        try {
            Thread.sleep(200);
            System.exit(0);
        } catch (InterruptedException e) {
            // Zzzzz
        }
    }

    private ExampleWebserver() {
        throw new IllegalStateException("Do not use this");
    }

}
