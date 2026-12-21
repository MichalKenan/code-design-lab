package test;

import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class ObservableFuture<V> extends Observable {

	private volatile V value; // written before any notification
	private boolean done;     // guarded by "this"

	public ObservableFuture(Future<V> future) {
		// One daemon waiter per instance: it blocks on future.get(), never polls,
		// ends right after completion/failure/cancel/interrupt and doesn't block JVM exit.
		Thread waiter = new Thread(() -> {
			V result;
			try {
				result = future.get();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			} catch (ExecutionException | CancellationException e) {
				return;
			}
			synchronized (this) {
				value = result;
				done = true;
				setChanged();
			}
			notifyObservers(); // outside the lock; observers added after "done" are notified in addObserver
		});
		waiter.setDaemon(true);
		waiter.start();
	}

	/** Returns the value if ready, otherwise null. Never waits. */
	public V get() {
		return value;
	}

	@Override
	public void addObserver(Observer o) {
		boolean late;
		synchronized (this) {
			late = done;
			if (!late)
				super.addObserver(o);
		}
		if (late)
			o.update(this, null); // already completed: notify immediately, once
	}
}
