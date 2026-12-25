package external.injection.config.foavin.examples.webserver;


import external.injection.config.foavin.examples.webserver.mb.mapper.XkeyvaluesMapper;
import external.injection.config.foavin.examples.webserver.mb.model.Xkeyvalues;
import io.avaje.http.api.*;
import io.avaje.jex.http.NotFoundException;
import jakarta.inject.Inject;

@Controller
@Path("/")
public class ExampleWebserverREST {

    private final ExampleWebserverBBDD bbdd;

    @Inject
    ExampleWebserverREST(ExampleWebserverBBDD bbdd) {
        this.bbdd = bbdd;
    }

    @Get("/{keyName}")
    public Xkeyvalues get(String keyName) {
        Xkeyvalues xkeyvalues = bbdd.withMapperGet(XkeyvaluesMapper.class, m ->
            m.selectByPrimaryKey(keyName));
        if (xkeyvalues == null) {
            throw new NotFoundException("Not found xkeyvalue by key: " + keyName);
        } else {
            return xkeyvalues;
        }
    }

    @Post("/close")
    public String post() {
        Thread t = new Thread(ExampleWebserver::realSleepAndExit);
        t.setName("OnChangeHelper_" + System.currentTimeMillis());
        t.setDaemon(true);
        t.start();
        return "Closing";
    }

    @ExceptionHandler(statusCode = 404)
    public String notFoundHandler(NotFoundException exception) {
        return "Error 404 : " + exception.getMessage();
    }

    @ExceptionHandler(statusCode = 500)
    public String errorHandler(Exception exception) {
        System.out.println("Error 500 : " + exception.getMessage());
        exception.printStackTrace();
        return exception.getMessage();
    }

}