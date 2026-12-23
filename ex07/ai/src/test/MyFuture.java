package test;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A simplified imitation of CompletableFuture.
 * Actions can be registered before or after the value is set.
 * Everything runs synchronously on the calling thread (sequential use only).
 */
public class MyFuture<V> {
	private V v;                 // the value (may legitimately be null)
	private boolean hasValue;    // distinguishes "set(null)" from "not set yet"
	private List<Consumer<V>> pendingActions = new ArrayList<>(); // actions waiting for the value

	/**
	 * Provides the value and runs all pending actions in registration order.
	 * Only the first call has an effect; later calls are ignored.
	 */
	public void set(V value) {
		if (hasValue)
			return;
		v = value;
		hasValue = true;

		// Detach the list first so each action runs exactly once.
		List<Consumer<V>> toRun = pendingActions;
		pendingActions = new ArrayList<>();
		for (Consumer<V> action : toRun)
			action.accept(v); // an exception propagates to the caller of set()
	}

	/**
	 * Registers a function on this future and returns a new future holding its result.
	 * @throws NullPointerException if f is null
	 */
	public <R> MyFuture<R> thenDo(Function<V, R> f) {
		Objects.requireNonNull(f);
		MyFuture<R> next = new MyFuture<>();
		register(value -> next.set(f.apply(value)));
		return next;
	}

	/**
	 * Registers a consumer that receives the value. Ends the chain (returns nothing).
	 * @throws NullPointerException if c is null
	 */
	public void finallyDo(Consumer<V> c) {
		Objects.requireNonNull(c);
		register(c);
	}

	// Runs the action immediately if the value exists, otherwise keeps it until set().
	private void register(Consumer<V> action) {
		if (hasValue)
			action.accept(v);
		else
			pendingActions.add(action);
	}
}
