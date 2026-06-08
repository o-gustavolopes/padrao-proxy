package com.example.proxy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class TestRunner {

    private TestRunner() {}

    public static int run(Class<?> testClass) {
        System.out.println("Executando testes em " + testClass.getSimpleName());
        System.out.println("------------------------------------------------------------");

        Object instance;
        try {
            instance = testClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            System.out.println("Falha ao instanciar " + testClass.getName() + ": " + e);
            return 1;
        }

        List<Method> tests = new ArrayList<>();
        for (Method m : testClass.getDeclaredMethods()) {
            if (m.getName().startsWith("test")
                    && m.getParameterCount() == 0
                    && java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                tests.add(m);
            }
        }
        tests.sort((a, b) -> a.getName().compareTo(b.getName()));

        int passed = 0;
        int failed = 0;
        for (Method m : tests) {
            try {
                m.invoke(instance);
                System.out.println("  [OK]   " + m.getName());
                passed++;
            } catch (Throwable t) {
                Throwable cause = t.getCause() != null ? t.getCause() : t;
                System.out.println("  [FAIL] " + m.getName() + " -> " + cause);
                failed++;
            }
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("Resumo: " + passed + " passou(aram), " + failed + " falhou(aram).");
        return failed == 0 ? 0 : 1;
    }

    public static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " | esperado=" + expected + " atual=" + actual);
        }
    }

    public static void assertTrue(boolean condition, String msg) {
        if (!condition) throw new AssertionError(msg);
    }

    public static void assertFalse(boolean condition, String msg) {
        if (condition) throw new AssertionError(msg);
    }

    public static void assertThrows(Class<? extends Throwable> expected, Runnable runnable, String msg) {
        try {
            runnable.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) return;
            throw new AssertionError(msg + " | esperava " + expected.getName() + " mas veio " + t.getClass().getName());
        }
        throw new AssertionError(msg + " | esperava exceção " + expected.getName() + " mas nada foi lançado");
    }
}
