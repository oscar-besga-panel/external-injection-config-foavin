package external.injection.config.foavin.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class OnChangeHelper {

    private final List<Runnable> listener = new ArrayList<>();
    private final AtomicBoolean asyncLaunch = new AtomicBoolean(false);

    public void setAsyncLauch(boolean isAsync) {
        asyncLaunch.set(isAsync);
    }

    public boolean isAsyncLauch() {
        return asyncLaunch.get();
    }

    public void addListener(Runnable action) {
        listener.add(action);
    }

    public void onChange() {
        if (asyncLaunch.get()) {
            launchEventAsync();
        } else {
            launchEvent();
        }
    }

    private void launchEvent() {
        listener.forEach(Runnable::run);
    }

    void launchEventAsync() {
        Thread t = new Thread(this::launchEvent);
        t.setName("OnChangeHelper_" + System.currentTimeMillis());
        t.setDaemon(true);
        t.start();
    }

}
