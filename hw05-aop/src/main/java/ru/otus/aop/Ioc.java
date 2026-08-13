package ru.otus.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Ioc {

    private Ioc() {}

    public static TestLoggingInterface createTestLogging() {
        InvocationHandler handler = new LogInvocationHandler(new TestLogging());
        return (TestLoggingInterface) Proxy.newProxyInstance(
                Ioc.class.getClassLoader(),
                new Class<?>[] {TestLoggingInterface.class},
                handler);
    }

    static class LogInvocationHandler implements InvocationHandler {
        private final TestLoggingInterface target;
        private final Set<String> loggedMethods = new HashSet<>();

        LogInvocationHandler(TestLoggingInterface target) {
            this.target = target;
            for (Method method : target.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(Log.class)) {
                    loggedMethods.add(signature(method));
                }
            }
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (loggedMethods.contains(signature(method))) {
                String params = Arrays.stream(args)
                        .map(String::valueOf)
                        .collect(Collectors.joining(", "));
                System.out.println("executed method: " + method.getName() + ", param: " + params);
            }
            return method.invoke(target, args);
        }

        private static String signature(Method method) {
            return method.getName() + Arrays.toString(method.getParameterTypes());
        }
    }
}