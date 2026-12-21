package test;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Active Object: tasks pushed from any thread are executed one after the
 * other, in order, on a single dedicated background thread.
 * Lifecycle: OPEN -> CLOSING (close() called) -> CLOSED (worker terminated).
 */
public class Q1b {

	/** Unbounded FIFO queue; take() blocks, so an idle worker does not spin. */
	private final BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();
	private final Thread worker;
	/** Guards 'open' so that push() and close() cannot interleave. */
	private final Object lock = new Object();
	private boolean open = true;

	/** Marks the end of the queue; enqueued once by close(). */
	private static final Runnable STOP = () -> {};

	public Q1b() {
		worker = new Thread(this::run, "Q1b-worker");
		worker.start();
	}

	private void run() {
		while (true) {
			Runnable r;
			try {
				r = queue.take();
			} catch (InterruptedException e) {
				continue; // interrupts must not drop tasks or end the worker early
			}
			if (r == STOP)
				return; // everything accepted before close() has already run
			try {
				r.run();
			} catch (Throwable t) {
				// a failing task must not kill the worker or affect later tasks
			}
		}
	}

	/** Accepts a task for background execution; silently ignored once closing. */
	public void push(Runnable r) {
		if (r == null)
			return;
		synchronized (lock) {
			if (open)
				queue.add(r);
		}
	}

	/**
	 * Stops accepting tasks, lets all accepted tasks finish, and returns after
	 * the worker has terminated. Repeated calls do not start a second shutdown.
	 * If called from the worker itself (from inside a task) it does not wait
	 * for its own termination.
	 */
	public void close() {
		synchronized (lock) {
			if (open) {
				open = false;
				queue.add(STOP); // queued after every accepted task
			}
		}
		if (Thread.currentThread() == worker)
			return;
		boolean interrupted = false;
		while (worker.isAlive()) {
			try {
				worker.join();
			} catch (InterruptedException e) {
				interrupted = true; // keep waiting; restore the flag afterwards
			}
		}
		if (interrupted)
			Thread.currentThread().interrupt();
	}
}
