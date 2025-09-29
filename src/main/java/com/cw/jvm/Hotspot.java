package com.cw.jvm;

import tech.medivh.classpy.classfile.ClassFile;
import tech.medivh.classpy.classfile.MethodInfo;

import java.io.File;
import java.util.Arrays;

/**
 * @author thisdcw
 * @date 2025年09月29日 13:56
 */
public class Hotspot {

    private final String mainClass;

    private final BootstrapClassLoader classLoader;


    public Hotspot(String mainClass, String classPathStr) {
        this.mainClass = mainClass;
        this.classLoader = new BootstrapClassLoader(Arrays.asList(classPathStr.split(File.pathSeparator)));
    }


    public void start() throws Exception {
        ClassFile classFile = classLoader.loadClass(mainClass);
        StackFrame stackFrame = new StackFrame(classFile.getMainMethod(), classFile.getConstantPool());
        Thread thread = new Thread("main", stackFrame, classLoader);
        thread.start();
    }


}
