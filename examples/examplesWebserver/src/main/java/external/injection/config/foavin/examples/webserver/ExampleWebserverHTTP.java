package external.injection.config.foavin.examples.webserver;


import external.injection.config.foavin.Config;
import io.avaje.jex.Jex;
import io.avaje.jex.Routing;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.Executors;

@Singleton
public class ExampleWebserverHTTP implements AutoCloseable {


    private Jex.Server jexServer;

    @Inject
    public ExampleWebserverHTTP(@Config("host") String host, @Config("port") int port,
                                List<Routing.HttpService> httpServices) {
        Jex jex = Jex.create();
        jex.config( config -> {
            config.executor(Executors.newSingleThreadExecutor());
            config.host(host);
            config.port(port);
        });
        httpServices.forEach(jex::routing);
        jexServer = jex.start();
        System.out.println("Webserver provided");
    }

    @Override
    public synchronized void close() {
        if (jexServer != null) {
            System.out.println("Closing webserver");
            jexServer.shutdown();
            jexServer = null;
        }
    }

}
