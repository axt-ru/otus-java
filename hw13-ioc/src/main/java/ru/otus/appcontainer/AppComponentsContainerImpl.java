package ru.otus.appcontainer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.reflections.Reflections;
import ru.otus.appcontainer.api.AppComponent;
import ru.otus.appcontainer.api.AppComponentsContainer;
import ru.otus.appcontainer.api.AppComponentsContainerConfig;

public class AppComponentsContainerImpl implements AppComponentsContainer {

    private final List<Object> appComponents = new ArrayList<>();
    private final Map<String, Object> appComponentsByName = new HashMap<>();

    public AppComponentsContainerImpl(Class<?> initialConfigClass) {
        processConfig(initialConfigClass);
    }

    public AppComponentsContainerImpl(Class<?>... initialConfigClasses) {
        processConfigs(Arrays.asList(initialConfigClasses));
    }

    public AppComponentsContainerImpl(String packageName) {
        if (packageName == null || packageName.isBlank()) {
            throw new AppComponentException("Имя пакета не может быть пустым");
        }
        var configClasses = new Reflections(packageName).getTypesAnnotatedWith(AppComponentsContainerConfig.class);
        if (configClasses.isEmpty()) {
            throw new AppComponentException("В пакете %s не найдено ни одной конфигурации".formatted(packageName));
        }
        processConfigs(new ArrayList<>(configClasses));
    }

    private void processConfigs(List<Class<?>> configClasses) {
        configClasses.forEach(this::checkConfigClass);
        configClasses.stream()
                .sorted(Comparator.comparingInt(configClass ->
                        configClass.getAnnotation(AppComponentsContainerConfig.class).order()))
                .forEach(this::processConfig);
    }

    private void processConfig(Class<?> configClass) {
        checkConfigClass(configClass);
        var configInstance = createConfigInstance(configClass);

        Arrays.stream(configClass.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(AppComponent.class))
                .sorted(Comparator.comparingInt(
                        method -> method.getAnnotation(AppComponent.class).order()))
                .forEach(method -> addComponent(
                        method.getAnnotation(AppComponent.class).name(), createComponent(configInstance, method)));
    }

    private void checkConfigClass(Class<?> configClass) {
        if (!configClass.isAnnotationPresent(AppComponentsContainerConfig.class)) {
            throw new IllegalArgumentException(String.format("Given class is not config %s", configClass.getName()));
        }
    }

    private Object createConfigInstance(Class<?> configClass) {
        try {
            var constructor = configClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new AppComponentException(
                    "Не удалось создать конфигурацию %s".formatted(configClass.getName()), ex);
        }
    }

    private Object createComponent(Object configInstance, Method method) {
        var args = Arrays.stream(method.getParameterTypes())
                .map(this::getAppComponent)
                .toArray();
        try {
            method.setAccessible(true);
            return method.invoke(configInstance, args);
        } catch (ReflectiveOperationException ex) {
            throw new AppComponentException("Не удалось создать компонент методом %s".formatted(method.getName()), ex);
        }
    }

    private void addComponent(String componentName, Object component) {
        if (appComponentsByName.containsKey(componentName)) {
            throw new AppComponentException("Компонент с именем '%s' уже существует".formatted(componentName));
        }
        appComponentsByName.put(componentName, component);
        appComponents.add(component);
    }

    @Override
    public <C> C getAppComponent(Class<C> componentClass) {
        var candidates =
                appComponents.stream().filter(componentClass::isInstance).toList();

        if (candidates.isEmpty()) {
            throw new AppComponentException("Компонент типа %s не найден".formatted(componentClass.getName()));
        }
        if (candidates.size() > 1) {
            throw new AppComponentException(
                    "Найдено несколько компонентов типа %s: %d".formatted(componentClass.getName(), candidates.size()));
        }
        return componentClass.cast(candidates.get(0));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <C> C getAppComponent(String componentName) {
        var component = appComponentsByName.get(componentName);
        if (component == null) {
            throw new AppComponentException("Компонент с именем '%s' не найден".formatted(componentName));
        }
        return (C) component;
    }
}
