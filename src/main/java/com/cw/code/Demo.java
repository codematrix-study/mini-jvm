package com.cw.code;

/**
 * @author thisdcw
 * @date 2025年09月29日 14:43
 */
public class Demo {
    public static void main(String[] args) {
        System.out.println(2);
        System.out.println(max(1, 4));
    }

    public static int max(int a, int b) {
        if (a > b) {
            return a;
        }
        return b;
    }
}
