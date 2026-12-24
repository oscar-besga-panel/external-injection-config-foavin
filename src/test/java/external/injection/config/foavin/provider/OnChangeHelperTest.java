package external.injection.config.foavin.provider;

import io.avaje.inject.test.InjectTest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@InjectTest
class OnChangeHelperTest {

    @Test
    void defaultsToSynchronousAndAllowsTogglingAsyncFlag() {
        OnChangeHelper defaultHelper = new OnChangeHelper();
        assertFalse(defaultHelper.isAsyncLauch());

        defaultHelper.setAsyncLauch(true);
        assertTrue(defaultHelper.isAsyncLauch());

        OnChangeHelper asyncHelper = new OnChangeHelper(true);
        assertTrue(asyncHelper.isAsyncLauch());
    }

    @Test
    void changeEventInvokesListenersSynchronouslyInRegistrationOrder() {
        OnChangeHelper helper = new OnChangeHelper();
        List<String> order = new ArrayList<>();

        OnChangeListener first = () -> order.add("first");
        OnChangeListener second = () -> order.add("second");

        helper.addListener(first);
        helper.addListener(second);

        helper.changeEvent();
        helper.changeEvent();

        assertEquals(List.of("first", "second", "first", "second"), order);
    }

    @Test
    void removeListenerStopsFurtherNotifications() {
        OnChangeHelper helper = new OnChangeHelper();
        AtomicInteger calls = new AtomicInteger();

        OnChangeListener listener = calls::incrementAndGet;
        helper.addListener(listener);
        helper.changeEvent();
        assertEquals(1, calls.get());

        helper.removeListener(listener);
        helper.changeEvent();
        assertEquals(1, calls.get());
    }

    @Test
    void changeEventWithNoListenersIsNoOp() {
        OnChangeHelper helper = new OnChangeHelper();
        helper.changeEvent();

        helper.setAsyncLauch(true);
        helper.changeEvent();
    }

    @Test
    void changeEventAsyncRunsOnNamedDaemonThread() throws InterruptedException {
        OnChangeHelper helper = new OnChangeHelper(true);
        CountDownLatch latch = new CountDownLatch(2);
        List<String> executionOrder = new ArrayList<>();
        AtomicReference<Thread> workerThread = new AtomicReference<>();

        helper.addListener(() -> {
            workerThread.set(Thread.currentThread());
            executionOrder.add("one");
            latch.countDown();
        });
        helper.addListener(() -> {
            executionOrder.add("two");
            latch.countDown();
        });

        helper.changeEvent();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Async listeners did not finish in time");
        assertEquals(List.of("one", "two"), executionOrder);

        Thread thread = workerThread.get();
        assertNotNull(thread);
        assertTrue(thread.isDaemon(), "Async worker thread should be a daemon thread");
        assertTrue(thread.getName().startsWith("OnChangeHelper_"),
                "Unexpected thread name: " + thread.getName());
    }
}