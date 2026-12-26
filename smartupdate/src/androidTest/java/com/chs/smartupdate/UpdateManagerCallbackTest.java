package com.chs.smartupdate;

import androidx.test.platform.app.InstrumentationRegistry;
import java.util.concurrent.atomic.AtomicReference;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.chs.smartupdate.api.IUpdateCallback;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class UpdateManagerCallbackTest {
    private static void set(UpdateManager manager, String name, Object value) throws Exception {
        Field field = UpdateManager.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(manager, value);
    }

    private static class Callback implements IUpdateCallback {
        int progress, completed, errors;
        public void noNewApp() {}
        public void beforeUpdate() {}
        public void onProgress(int p, long length, int index, int count) { progress++; }
        public void onCompleted() { completed++; }
        public void onError(String error) { errors++; }
        public void onCancelUpdate() {}
        public void onBackgroundTrigger() {}
    }

    private void exercise(boolean cleared) throws Exception {
        UpdateManager manager = UpdateManager.getInstance();
        set(manager, "mDispatcher", new UpdateManager.Dispatcher());
        Object target = cleared ? new WeakReference<Object>(null) : null;
        set(manager, "mActivityTarget", target);
        set(manager, "mUpdateDialogTarget", target);
        Callback callback = new Callback();
        manager.register(callback);
        try {
            manager.onProgress(30, 100L, 1, 2);
            manager.onCompleted();
            set(manager, "mUpdateDialogTarget", target);
            manager.onError("failure");
            assertEquals(1, callback.progress);
            assertEquals(1, callback.completed);
            assertEquals(1, callback.errors);
        } finally {
            manager.unRegister(callback);
            set(manager, "mActivityTarget", null);
            set(manager, "mUpdateDialogTarget", null);
        }
    }

    private void runCase(final boolean cleared) throws Throwable {
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(new Runnable() {
            @Override public void run() {
                try { exercise(cleared); } catch (Throwable t) { failure.set(t); }
            }
        });
        if (failure.get() != null) throw failure.get();
    }

    @Test public void nullTargets() throws Throwable { runCase(false); }
    @Test public void clearedTargets() throws Throwable { runCase(true); }
}
