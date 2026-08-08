package ru.otus.framework;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {

    public static void run(String className) throws ClassNotFoundException {
        run(Class.forName(className));
    }

    public static void run(Class<?> testClass) {
        List<Method> beforeMethods = new ArrayList<>();
        List<Method> testMethods = new ArrayList<>();
        List<Method> afterMethods = new ArrayList<>();

        for (Method method : testClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Before.class)) {
                beforeMethods.add(method);
            }
            if (method.isAnnotationPresent(Test.class)) {
                testMethods.add(method);
            }
            if (method.isAnnotationPresent(After.class)) {
                afterMethods.add(method);
            }
        }

        int passed = 0;
        int failed = 0;

        for (Method testMethod : testMethods) {
            if (runSingleTest(testClass, beforeMethods, testMethod, afterMethods)) {
                passed++;
            } else {
                failed++;
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Всего тестов: " + testMethods.size());
        System.out.println("Успешно:      " + passed);
        System.out.println("Провалено:    " + failed);
    }

    private static boolean runSingleTest(Class<?> testClass, List<Method> beforeMethods,
                                         Method testMethod, List<Method> afterMethods) {
        System.out.println("Запуск теста: " + testMethod.getName());
        try {
            Object testInstance = testClass.getDeclaredConstructor().newInstance();
            try {
                for (Method before : beforeMethods) {
                    before.invoke(testInstance);
                }
                testMethod.invoke(testInstance);
                System.out.println("  УСПЕХ");
                return true;
            } finally {
                for (Method after : afterMethods) {
                    after.invoke(testInstance);
                }
            }
        } catch (InvocationTargetException e) {
            System.out.println("  ПРОВАЛ: " + e.getCause());
            return false;
        } catch (Exception e) {
            System.out.println("  ОШИБКА запуска: " + e);
            return false;
        }
    }
}