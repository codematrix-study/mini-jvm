package com.cw.jvm;

import java.io.File;

/**
 * @author thisdcw
 * @date 2025年09月29日 13:50
 */
public class Main {
    public static void main(String[] args) throws Exception {
        Hotspot hotspot = new Hotspot("com.cw.code.Demo", "D:\\code\\mini-jvm\\target\\classes"+ File.separator);
        hotspot.start();
    }
}
