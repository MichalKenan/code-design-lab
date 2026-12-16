package test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;


public class PlayListIterator implements Iterator<String> {

	// Pending items; the top of the stack is the next item to visit.
	private final Deque<Item> stack = new ArrayDeque<>();

	public PlayListIterator(PlayList pl) {
		Objects.requireNonNull(pl, "playlist must not be null");
		stack.push(pl);
	}


	@Override
	public boolean hasNext() {
		while (!stack.isEmpty()) {
			Item current = stack.peek();
			if (!(current instanceof PlayList))
				return true;

			stack.pop();
			Item[] items = ((PlayList) current).getItems();
			if (items == null)
				continue;
			// Push in reverse so the first item ends up on top.
			for (int i = items.length - 1; i >= 0; i--) {
				if (items[i] != null) // ArrayDeque rejects null
					stack.push(items[i]);
			}
		}
		return false;
	}

	@Override
	public String next() {
		if (!hasNext())
			throw new NoSuchElementException();
		return stack.pop().name;
	}
}
