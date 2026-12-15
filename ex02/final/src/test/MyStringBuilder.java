package test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.Collections;

public class MyStringBuilder {
	// ---------- DO NOT Change ----------------
	ArrayList<Character> buff;
	
	public MyStringBuilder() {
		buff=new ArrayList<>();
	}
	
	public MyStringBuilder(char...ts) {
		buff=new ArrayList<>();
		for(char t : ts)
			buff.add(t);
	}
	
	// -----------------------------------------
	
	/**
	 * Adds the characters of the given string to the end of this builder.
	 *
	 * @param text the string to append
	 * @return this builder
	 * @throws NullPointerException if text is null
	 */
	public MyStringBuilder append(String text) {
		if (text == null) {
			throw new NullPointerException("text must not be null");
		}

		for (int i = 0; i < text.length(); i++) {
			buff.add(text.charAt(i));
		}

		return this;
	}
	
	/**
	 * Reverses the order of the characters in this builder.
	 *
	 * @return this builder
	 */
	public MyStringBuilder reverse() {
		Collections.reverse(buff);
		return this;
	}
	
	/**
	 * Applies an operation to each character in this builder.
	 *
	 * @param operation the operation to apply to each character
	 * @return this builder
	 * @throws NullPointerException if the operation or one of its results is null
	 */
	public MyStringBuilder apply(UnaryOperator<Character> operation) {
		if (operation == null) {
			throw new NullPointerException("operation must not be null");
		}

		List<Character> result = new ArrayList<>();

		for (Character c : buff) {
			Character updated = operation.apply(c);

			if (updated == null) {
				throw new NullPointerException("operation returned null");
			}

			result.add(updated);
		}

		buff.clear();
		buff.addAll(result);

		return this;
	}
	
	/**
	 * Returns the current characters as a string.
	 *
	 * @return a string containing the characters in this builder
	 */
	@Override
	public String toString() {
		char[] characters = new char[buff.size()];

		for (int i = 0; i < buff.size(); i++) {
			characters[i] = buff.get(i);
		}

		return new String(characters);
	}

	
}
