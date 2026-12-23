package test;

import java.util.concurrent.RecursiveTask;

/**
 * Finds the maximum value in a binary tree using the Fork/Join framework.
 * Each task handles one node: the left subtree is searched in a forked task
 * (possibly by another pool thread) while the current thread searches the
 * right subtree.
 */
public class ParMaxSearcher extends RecursiveTask<Integer> {

	private static final long serialVersionUID = 1L;

	private final BinTree node;

	/** Creates a task that searches the subtree rooted at {@code node}. */
	public ParMaxSearcher(BinTree node) {
		this.node = node;
	}

	/** Returns the maximum value in the subtree rooted at this task's node. */
	@Override
	protected Integer compute() {
		int max = node.get();

		BinTree left = node.getLeft();
		BinTree right = node.getRight();

		// Fork the left subtree so it may run on another thread.
		ParMaxSearcher leftTask = null;
		if (left != null) {
			leftTask = new ParMaxSearcher(left);
			leftTask.fork();
		}

		// Search the right subtree in the current thread.
		if (right != null) {
			max = Math.max(max, new ParMaxSearcher(right).compute());
		}

		// Wait for the left result.
		if (leftTask != null) {
			max = Math.max(max, leftTask.join());
		}

		return max;
	}

}
