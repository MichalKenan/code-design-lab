package test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * One stage of a linear processing pipeline. Each Pipe has a bounded FIFO
 * queue and its own worker thread, and supports exactly one operation.
 *
 * The pipeline is configured before data is added, each Pipe has a single
 * producer, and configuration and stop are performed by the main thread.
 */
public class Pipe<E> implements Stoppable {

	private static final int CAPACITY = 100;

	private final ArrayBlockingQueue<E> queue = new ArrayBlockingQueue<>(CAPACITY);
	private final Thread worker;
	private volatile Consumer<E> operation;
	private volatile boolean stopped;
	private Pipe<?> next;

	public Pipe() {
		worker = new Thread(this::processElements);
		worker.setDaemon(false);
		worker.start();
	}

	/** Blocks while the queue is full. Ignored if this Pipe is stopped. */
	public void add(E element) {
		if (stopped) {
			return;
		}
		try {
			queue.put(element);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public Pipe<E> filter(Predicate<E> predicate) {
		checkConfigurable();
		Pipe<E> output = new Pipe<>();
		next = output;
		operation = element -> {
			if (predicate.test(element)) {
				output.add(element);
			}
		};
		return output;
	}

	public <R> Pipe<R> map(Function<E, R> function) {
		checkConfigurable();
		Pipe<R> output = new Pipe<>();
		next = output;
		operation = element -> output.add(function.apply(element));
		return output;
	}

	public void forEach(Consumer<E> consumer) {
		checkConfigurable();
		operation = consumer;
	}

	/**
	 * Stops this Pipe and all downstream Pipes. Does not wait for the workers
	 * to terminate; an operation that is already running may finish.
	 */
	@Override
	public void stop() {
		stopped = true;
		queue.clear(); // releases a blocked producer
		worker.interrupt();
		if (next != null) {
			next.stop();
		}
	}

	private void checkConfigurable() {
		if (stopped) {
			throw new IllegalStateException("Pipe is stopped");
		}
		if (operation != null) {
			throw new IllegalStateException("Pipe is already configured");
		}
	}

	private void processElements() {
		while (!stopped) {
			try {
				E element = queue.take();
				if (!stopped) {
					operation.accept(element);
				}
			} catch (InterruptedException e) {
				// The loop condition decides whether to terminate.
			} catch (RuntimeException e) {
				// The failed element is skipped.
			}
		}
	}
}
