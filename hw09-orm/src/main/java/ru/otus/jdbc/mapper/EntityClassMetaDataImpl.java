package ru.otus.jdbc.mapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

public class EntityClassMetaDataImpl<T> implements EntityClassMetaData<T> {

    private final String name;
    private final Constructor<T> constructor;
    private final Field idField;
    private final List<Field> allFields;
    private final List<Field> fieldsWithoutId;

    public EntityClassMetaDataImpl(Class<T> entityClass) {
        if (entityClass == null) {
            throw new IllegalArgumentException("Класс сущности не может быть null");
        }
        this.name = entityClass.getSimpleName().toLowerCase();
        this.constructor = findDefaultConstructor(entityClass);
        this.allFields = Arrays.stream(entityClass.getDeclaredFields())
                .filter(field -> !field.isSynthetic())
                .filter(field -> !Modifier.isStatic(field.getModifiers()))
                .toList();
        this.idField = findIdField(entityClass);
        this.fieldsWithoutId =
                allFields.stream().filter(field -> !field.equals(idField)).toList();
    }

    private Constructor<T> findDefaultConstructor(Class<T> entityClass) {
        try {
            return entityClass.getDeclaredConstructor();
        } catch (NoSuchMethodException ex) {
            throw new IllegalArgumentException(
                    "У класса %s нет конструктора без параметров".formatted(entityClass.getName()), ex);
        }
    }

    private Field findIdField(Class<T> entityClass) {
        var idFields = allFields.stream()
                .filter(field -> field.isAnnotationPresent(Id.class))
                .toList();
        if (idFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "В классе %s нет поля, помеченного аннотацией @Id".formatted(entityClass.getName()));
        }
        if (idFields.size() > 1) {
            throw new IllegalArgumentException(
                    "В классе %s несколько полей с аннотацией @Id".formatted(entityClass.getName()));
        }
        return idFields.get(0);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Constructor<T> getConstructor() {
        return constructor;
    }

    @Override
    public Field getIdField() {
        return idField;
    }

    @Override
    public List<Field> getAllFields() {
        return allFields;
    }

    @Override
    public List<Field> getFieldsWithoutId() {
        return fieldsWithoutId;
    }
}
