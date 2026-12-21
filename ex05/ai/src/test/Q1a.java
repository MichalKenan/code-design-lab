package test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q1a {

	ExecutorService es;

	public Q1a() {
		es=Executors.newSingleThreadExecutor();
	}


	public void close(){
		es.shutdown();
	}

	/**
	 * Runs {@code f} on the background thread of the executor and returns
	 * a Future for its result.
	 * Result delivery, exception propagation (via {@code Future.get()}) and
	 * rejection after {@link #close()} (RejectedExecutionException) are
	 * the standard behavior of {@link ExecutorService#submit(Callable)}.
	 *
	 * @param f the computation to run
	 * @return a Future holding the value returned by {@code f}
	 */
	public <V> Future<V> threadIt(Callable<V> f) {
		return es.submit(f);
	}

}
