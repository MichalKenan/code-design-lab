package test;

import java.util.Observable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class ObservableFuture<V> extends Observable {

	private final Future<V> future;
	private volatile V value;

	public ObservableFuture(Future<V> future) {
		this.future = future;
		Thread waiter = new Thread(() -> {
			try {
				V v = future.get(); // wait in the background
				value = v;
				setChanged();
				notifyObservers(v);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} catch (ExecutionException e) {
				// task failed: no value will ever arrive
			}
		});
		waiter.setDaemon(true);
		waiter.start();
	}

	// returns the value without waiting; null if it is not ready yet
	public V get() {
		return value;
	}
}
