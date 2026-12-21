package test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Active Object that executes tasks sequentially using a single worker thread.
 */
public class Q1b {

	private final BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();
    private final Thread worker;
    private final Object lock = new Object();
    private boolean open = true;

    // Special task that signals the worker to terminate.
    private static final Runnable STOP = () -> {};

	/**
     * Creates and starts the worker thread.
     */
    public Q1b() {
        worker = new Thread(this::run);
        worker.start();
    }

	/**
     * Processes queued tasks until the stop marker is reached.
     */
    private void run() {
        while (true) {
            Runnable r;

            try {
                r = queue.take();
            } catch (InterruptedException e) {
                // Shutdown is controlled by STOP, not by interrupts.
                continue;
            }

            if (r == STOP)
                return;

            try {
                r.run();
            } catch (RuntimeException e) {
                // A failed task must not prevent subsequent tasks from running.
            }
        }
    }

	
	/**
     * Adds a task to the queue if shutdown has not started.
     */
    public void push(Runnable r) {
        synchronized (lock) {
            if (open)
                queue.add(r);
        }
    }
	
	/**
     * Stops accepting new tasks and waits for accepted tasks to finish.
     * The worker never waits for its own termination.
     */
    public void close() {
        synchronized (lock) {
            if (open) {
                open = false;
                queue.add(STOP);
            }
        }

        // Prevent the worker from joining itself.
        if (Thread.currentThread() == worker)
            return;

        boolean interrupted = false;

        while (worker.isAlive()) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }

        // Restore the caller's interrupt status after shutdown.
        if (interrupted)
            Thread.currentThread().interrupt();
    }
}