package test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Executes tasks asynchronously using a single worker thread.
 */
public class Q1a {
	
	ExecutorService es;
	
	public Q1a() {
		es=Executors.newSingleThreadExecutor();
	}

	/**
     * Stops accepting new tasks and allows accepted tasks to finish.
     */
	public void close(){
		es.shutdown();
	}
	
	/**
     * Submits a task for background execution and returns its Future.
     */
    public <V> Future<V> threadIt(Callable<V> f) {
        return es.submit(f);
    }

}
