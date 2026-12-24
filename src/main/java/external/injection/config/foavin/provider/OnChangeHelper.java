package external.injection.config.foavin.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Class that supports onchange on ConfigProvider
 * You can add listeners, as OnChangeListener objects
 * By default is not asynchronous, but that can be changed
 * If async, it creates its own daemon thread to execute the listeners actions one by one
 */
public class OnChangeHelper {



    private final List<OnChangeListener> listeners = new ArrayList<>();

    private final AtomicBoolean asyncLaunch = new AtomicBoolean(false);

    public OnChangeHelper() {}

    public OnChangeHelper(boolean isAsync) {
        setAsyncLauch(isAsync);
    }

    public void setAsyncLauch(boolean isAsync) {
        asyncLaunch.set(isAsync);
    }

    public boolean isAsyncLauch() {
        return asyncLaunch.get();
    }

    public void addListener(OnChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(OnChangeListener listener) {
        listeners.remove(listener);
    }

    public void changeEvent() {
        if (asyncLaunch.get()) {
            launchEventAsync();
        } else {
            launchEvent();
        }
    }

    private void launchEvent() {
        listeners.forEach(OnChangeListener::onChange);
    }

    void launchEventAsync() {
        Thread t = new Thread(this::launchEvent);
        t.setName("OnChangeHelper_" + System.currentTimeMillis());
        t.setDaemon(true);
        t.start();
    }

}
