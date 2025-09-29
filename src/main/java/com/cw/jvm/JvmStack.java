package com.cw.jvm;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * @author thisdcw
 * @date 2025年09月29日 14:53
 */
public class JvmStack {

    private final Deque<StackFrame> stack = new ArrayDeque<>();

    public void push(StackFrame frame) {
        stack.push(frame);
    }

    public StackFrame pop() {
        return stack.pop();
    }

    public StackFrame peek() {
        return stack.peek();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
