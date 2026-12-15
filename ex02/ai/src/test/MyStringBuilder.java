package test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;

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
	
	public MyStringBuilder append(String text) {
		if (text == null)
			throw new NullPointerException("text must not be null");
		for (int i = 0; i < text.length(); i++)
			buff.add(text.charAt(i));
		return this;
	}

	public MyStringBuilder reverse() {
		Collections.reverse(buff);
		return this;
	}

	public MyStringBuilder apply(UnaryOperator<Character> operation) {
		if (operation == null)
			throw new NullPointerException("operation must not be null");
		List<Character> result = new ArrayList<>(buff.size());
		for (Character c : new ArrayList<>(buff)) {
			Character r = operation.apply(c);
			if (r == null)
				throw new NullPointerException("operation returned null");
			result.add(r);
		}
		buff.clear();
		buff.addAll(result);
		return this;
	}

	@Override
	public String toString() {
		char[] chars = new char[buff.size()];
		for (int i = 0; i < chars.length; i++)
			chars[i] = buff.get(i);
		return new String(chars);
	}

	
}
