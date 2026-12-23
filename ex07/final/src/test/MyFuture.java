package test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A simplified implementation of CompletableFuture
 * that supports chaining actions.
 */
public class MyFuture<V> {
	private V v;
	private boolean hasValue; // Distinguishes null from an unset value.
    private final List<Consumer<V>> pendingActions = new ArrayList<>();

    /**
     * Stores the value and executes pending actions.
     * Subsequent calls are ignored.
     */
    public void set(V value) {
        if (hasValue)
            return;

        v = value;
        hasValue = true;

        try {
            for (Consumer<V> action : pendingActions)
                action.accept(v);
        } finally {
			// Since the future can only be set once, release references
    		// to actions that are no longer needed.
            pendingActions.clear();
        }
    }

    /**
     * Registers a function and returns a new future holding its result.
     */
    public <R> MyFuture<R> thenDo(Function<V, R> f) {
        if (f == null)
            throw new NullPointerException();

        MyFuture<R> next = new MyFuture<>();
        register(value -> next.set(f.apply(value)));

        return next;
    }

    /**
     * Registers a consumer without creating a new future.
     */
    public void finallyDo(Consumer<V> c) {
        if (c == null)
            throw new NullPointerException();

        register(c);
    }

    /**
     * Executes the action immediately or stores it for later execution.
     */
    private void register(Consumer<V> action) {
        if (hasValue)
            action.accept(v);
        else
            pendingActions.add(action);
    }
}
