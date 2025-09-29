package com.cw.jvm;

import tech.medivh.classpy.classfile.MethodInfo;
import tech.medivh.classpy.classfile.bytecode.Instruction;
import tech.medivh.classpy.classfile.constant.ConstantPool;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * @author thisdcw
 * @date 2025年09月29日 14:54
 */
public class StackFrame {

    final MethodInfo methodInfo;

    final Object[] localVariable;

    final Deque<Object> operandStack;

    final List<Instruction> codes;

    final ConstantPool constantPool;

    int currentIndex;

    public StackFrame(MethodInfo methodInfo, ConstantPool constantPool, Object... args) {
        this.methodInfo = methodInfo;
        this.localVariable = new Object[methodInfo.getMaxLocals()];
        this.operandStack = new ArrayDeque<>();
        this.codes = methodInfo.getCodes();
        this.constantPool = constantPool;

        System.arraycopy(args, 0, this.localVariable, 0, args.length);
    }

    public Instruction getNextInstruction() {
        return codes.get(currentIndex++);
    }

    public void pushObjectToOperandStack(Object o) {
        operandStack.push(o);
    }

    public void jumpTo(int index) {
        for (int i = 0; i < codes.size(); i++) {
            Instruction instruction = codes.get(i);
            if (instruction.getPc() == index) {
                this.currentIndex = i;
                return;
            }
        }
    }

}
