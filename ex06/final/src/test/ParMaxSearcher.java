package test;

import java.util.concurrent.RecursiveTask;

/**
 * Finds the maximum value in a binary tree using the Fork/Join framework.
 */
public class ParMaxSearcher extends RecursiveTask<Integer> {

	private static final long serialVersionUID = 1L;
	private final BinTree node;
	
	/**
     * Creates a search task for the subtree rooted at the given node.
     */
    public ParMaxSearcher(BinTree node) {
        this.node = node;
    }

	 /**
     * Returns the maximum value in this task's subtree.
     */
	@Override
	protected Integer compute() {
		return search(node);
	}	

	/**
     * Recursively searches the tree and combines the subtree results.
     */
    private static int search(BinTree node) {

        int max = node.get();
        BinTree left = node.getLeft();
        BinTree right = node.getRight();

        // Fork the left subtree to allow parallel execution.
        ParMaxSearcher leftTask = null;

        if (left != null) {
            leftTask = new ParMaxSearcher(left);
            leftTask.fork();
        }

        // Search the right subtree without creating another task object.
        if (right != null) {
            max = Math.max(max, search(right));
        }

        // Join the left task and combine the results.
        if (leftTask != null) {
            max = Math.max(max, leftTask.join());
        }

        return max;
    }

}
