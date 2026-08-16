package org.qtproject.qt.android;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
class QtThread {
    private final Thread m_qtThread;
    private final ArrayList<Runnable> m_pendingRunnables = new ArrayList<>();
    private boolean m_exit = false;

    public QtThread() {
        Thread thread = new Thread(new Runnable() { // from class: org.qtproject.qt.android.QtThread.1
            @Override // java.lang.Runnable
            public void run() {
                ArrayList arrayList;
                while (!QtThread.this.m_exit) {
                    try {
                        synchronized (QtThread.this.m_qtThread) {
                            try {
                                if (QtThread.this.m_pendingRunnables.isEmpty()) {
                                    QtThread.this.m_qtThread.wait();
                                }
                                arrayList = new ArrayList(QtThread.this.m_pendingRunnables);
                                QtThread.this.m_pendingRunnables.clear();
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                        Iterator it = arrayList.iterator();
                        while (it.hasNext()) {
                            ((Runnable) it.next()).run();
                        }
                    } catch (InterruptedException e2) {
                        e2.printStackTrace();
                    }
                }
            }
        });
        this.m_qtThread = thread;
        thread.setName("qtMainLoopThread");
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$run$0(Runnable runnable, Semaphore semaphore) {
        runnable.run();
        semaphore.release();
    }

    public void exit() {
        this.m_exit = true;
        synchronized (this.m_qtThread) {
            this.m_qtThread.notify();
        }
        try {
            this.m_qtThread.join();
        } catch (InterruptedException e2) {
            e2.printStackTrace();
        }
    }

    public void post(Runnable runnable) {
        synchronized (this.m_qtThread) {
            this.m_pendingRunnables.add(runnable);
            this.m_qtThread.notify();
        }
    }

    public void run(Runnable runnable) {
        Semaphore semaphore = new Semaphore(0);
        synchronized (this.m_qtThread) {
            this.m_pendingRunnables.add(new RunnableC0025l(runnable, semaphore, 4));
            this.m_qtThread.notify();
        }
        try {
            semaphore.acquire();
        } catch (InterruptedException e2) {
            e2.printStackTrace();
        }
    }

    public void sleep(int i2) {
        try {
            Thread.sleep(i2);
        } catch (InterruptedException e2) {
            e2.printStackTrace();
        }
    }
}
