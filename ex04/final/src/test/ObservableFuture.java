package test;

import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;


/**
 * Wraps a Future and notifies observers when its result becomes available.
 * The result can be retrieved without waiting for the computation.
 */
public class ObservableFuture<V> extends Observable{
	private volatile V value;
    private boolean done; // Accessed under synchronization.


	/**
     * Starts a background thread that waits for the Future's result.
     */
	public ObservableFuture(Future<V> future) {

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

            // Coordinate result publication with observer registration.
            synchronized (this) {
                value = result;
                done = true;
                setChanged();
            }

            // Notify observers without holding the shared lock.
            notifyObservers();
        });

        waiter.setDaemon(true);
        waiter.start();
    }
	
	 /**
     * Returns the result without blocking, or null if unavailable.
     */
    public V get() {
        return value;
    }

	/**
     * Registers an observer or immediately notifies it if the
     * computation has already completed successfully.
     */
    @Override
    public void addObserver(Observer o) {
        boolean late;

        synchronized (this) {
            late = done;

            if (!late) {
                super.addObserver(o);
            }
        }

        // Invoke late observers outside the shared lock.
        if (late) {
            o.update(this, null);
        }
    }
}
