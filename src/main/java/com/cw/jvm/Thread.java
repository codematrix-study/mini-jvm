package com.cw.jvm;

import tech.medivh.classpy.classfile.ClassFile;
import tech.medivh.classpy.classfile.MethodInfo;
import tech.medivh.classpy.classfile.bytecode.*;
import tech.medivh.classpy.classfile.constant.ConstantMethodrefInfo;
import tech.medivh.classpy.classfile.constant.ConstantPool;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * @author thisdcw
 * @date 2025年09月29日 14:53
 */
public class Thread {

    private final String threadName;

    private final JvmStack jvmStack;

    private final PcRegister pcRegister;

    private final BootstrapClassLoader classLoader;

    public Thread(String threadName, StackFrame stackFrame, BootstrapClassLoader classLoader) {
        this.threadName = threadName;
        this.classLoader = classLoader;
        this.jvmStack = new JvmStack();
        jvmStack.push(stackFrame);
        this.pcRegister = new PcRegister(jvmStack);
    }

    public void start() throws Exception {

        for (Instruction instruction : pcRegister) {
            System.out.println(instruction);
            ConstantPool constantPool = jvmStack.peek().constantPool;
            switch (instruction.getOpcode()) {
                case getstatic -> {
                    GetStatic getStatic = (GetStatic) instruction;
                    String className = getStatic.getClassName(constantPool);
                    String fieldName = getStatic.getFieldName(constantPool);
                    Object staticField;
                    if (className.contains("java")) {
                        Class<?> aClass = Class.forName(className);
                        Field declaredField = aClass.getDeclaredField(fieldName);
                        staticField = declaredField.get(null);
                        jvmStack.peek().pushObjectToOperandStack(staticField);
                    }
                }
                case iconst_1 -> jvmStack.peek().pushObjectToOperandStack(1);
                case iconst_2 -> jvmStack.peek().pushObjectToOperandStack(2);
                case iconst_4 -> jvmStack.peek().pushObjectToOperandStack(4);
                case iload_0 -> jvmStack.peek().pushObjectToOperandStack(jvmStack.peek().localVariable[0]);
                case iload_1 -> jvmStack.peek().pushObjectToOperandStack(jvmStack.peek().localVariable[1]);
                case invokevirtual -> {
                    InvokeVirtual invokeVirtual = (InvokeVirtual) instruction;
                    ConstantMethodrefInfo methodInfo = invokeVirtual.getMethodInfo(constantPool);
                    String className = methodInfo.className(constantPool);
                    String methodName = methodInfo.methodName(constantPool);
                    List<String> params = methodInfo.paramClassName(constantPool);
                    if (className.contains("java")) {
                        Class<?> aClass = Class.forName(className);
                        Method declaredMethod = aClass.getDeclaredMethod(methodName, params.stream().map(this::nameToClass).toArray(Class[]::new));
                        Object[] args = new Object[params.size()];
                        for (int index = args.length - 1; index >= 0; index--) {
                            args[index] = jvmStack.peek().operandStack.pop();
                        }
                        Object result = declaredMethod.invoke(jvmStack.peek().operandStack.pop(), args);
                        if (!methodInfo.isVoid(constantPool)) {
                            jvmStack.peek().pushObjectToOperandStack(result);
                        }
                        break;
                    }

                    ClassFile classFile = classLoader.loadClass(className);


                    MethodInfo finalMethodInfo = classFile.getMethods(methodName).get(0);
                    Object[] args = new Object[params.size() + 1];
                    for (int index = args.length - 1; index >= 0; index--) {
                        args[index] = jvmStack.peek().operandStack.pop();
                    }
                    StackFrame stackFrame = new StackFrame(finalMethodInfo, classFile.getConstantPool(), args);
                    jvmStack.push(stackFrame);
                }
                case invokestatic -> {
                    InvokeStatic invokeStatic = (InvokeStatic) instruction;
                    ConstantMethodrefInfo methodInfo = invokeStatic.getMethodInfo(constantPool);
                    String className = methodInfo.className(constantPool);
                    String methodName = methodInfo.methodName(constantPool);
                    List<String> params = methodInfo.paramClassName(constantPool);
                    if (className.contains("java")) {
                        Class<?> aClass = Class.forName(className);
                        Method declaredMethod = aClass.getDeclaredMethod(methodName, params.stream().map(this::nameToClass).toArray(Class[]::new));
                        Object[] args = new Object[params.size()];
                        for (int index = args.length - 1; index >= 0; index--) {
                            args[index] = jvmStack.peek().operandStack.pop();
                        }
                        Object result = declaredMethod.invoke(null, args);
                        if (!methodInfo.isVoid(constantPool)) {
                            jvmStack.peek().pushObjectToOperandStack(result);
                        }
                        break;
                    }
                    ClassFile classFile = classLoader.loadClass(className);
                    MethodInfo finalMethodInfo = classFile.getMethods(methodName).get(0);
                    Object[] args = new Object[params.size()];
                    for (int index = args.length - 1; index >= 0; index--) {
                        args[index] = jvmStack.peek().operandStack.pop();
                    }
                    StackFrame stackFrame = new StackFrame(finalMethodInfo, classFile.getConstantPool(), args);
                    jvmStack.push(stackFrame);
                }
                case if_icmple -> {
                    int value2 = (int) jvmStack.peek().operandStack.pop();
                    int value1 = (int) jvmStack.peek().operandStack.pop();
                    if (value1 <= value2) {
                        Branch branch = (Branch) instruction;
                        int jumpTo = branch.getJumpTo();
                        jvmStack.peek().jumpTo(jumpTo);
                    }
                }
                case ireturn -> {
                    int result = (int) jvmStack.peek().operandStack.pop();
                    jvmStack.pop();
                    jvmStack.peek().pushObjectToOperandStack(result);
                }
                case _return -> {
                    jvmStack.pop();
                }
                default -> throw new IllegalArgumentException("这个指令还没有实现 ==> " + instruction);
            }
        }
    }

    private Class<?> nameToClass(String className) {
        if ("int".equals(className)) {
            return int.class;
        }
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }
}
