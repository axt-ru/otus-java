package ru.otus.jdbc.mapper;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import ru.otus.core.repository.DataTemplate;
import ru.otus.core.repository.DataTemplateException;
import ru.otus.core.repository.executor.DbExecutor;

/** Сохраняет объект в базу, читает объект из базы */
public class DataTemplateJdbc<T> implements DataTemplate<T> {

    private final DbExecutor dbExecutor;
    private final EntitySQLMetaData entitySQLMetaData;
    private final EntityClassMetaData<T> entityClassMetaData;

    public DataTemplateJdbc(
            DbExecutor dbExecutor,
            EntitySQLMetaData entitySQLMetaData,
            EntityClassMetaData<T> entityClassMetaData) {
        if (dbExecutor == null || entitySQLMetaData == null || entityClassMetaData == null) {
            throw new IllegalArgumentException("Все зависимости DataTemplateJdbc обязательны");
        }
        this.dbExecutor = dbExecutor;
        this.entitySQLMetaData = entitySQLMetaData;
        this.entityClassMetaData = entityClassMetaData;
    }

    @Override
    public Optional<T> findById(Connection connection, long id) {
        return dbExecutor.executeSelect(connection, entitySQLMetaData.getSelectByIdSql(), List.of(id), rs -> {
            try {
                if (rs.next()) {
                    return createEntity(rs);
                }
                return null;
            } catch (SQLException ex) {
                throw new DataTemplateException(ex);
            }
        });
    }

    @Override
    public List<T> findAll(Connection connection) {
        return dbExecutor
                .executeSelect(connection, entitySQLMetaData.getSelectAllSql(), Collections.emptyList(), rs -> {
                    var entities = new ArrayList<T>();
                    try {
                        while (rs.next()) {
                            entities.add(createEntity(rs));
                        }
                        return entities;
                    } catch (SQLException ex) {
                        throw new DataTemplateException(ex);
                    }
                })
                .orElseGet(ArrayList::new);
    }

    @Override
    public long insert(Connection connection, T entity) {
        var params = fieldValues(entity, entityClassMetaData.getFieldsWithoutId());
        return dbExecutor.executeStatement(connection, entitySQLMetaData.getInsertSql(), params);
    }

    @Override
    public void update(Connection connection, T entity) {
        var params = fieldValues(entity, entityClassMetaData.getFieldsWithoutId());
        params.add(fieldValue(entity, entityClassMetaData.getIdField()));
        dbExecutor.executeStatement(connection, entitySQLMetaData.getUpdateSql(), params);
    }

    private T createEntity(ResultSet rs) {
        try {
            var constructor = entityClassMetaData.getConstructor();
            constructor.setAccessible(true);
            var entity = constructor.newInstance();
            for (var field : entityClassMetaData.getAllFields()) {
                field.setAccessible(true);
                field.set(entity, rs.getObject(field.getName(), field.getType()));
            }
            return entity;
        } catch (Exception ex) {
            throw new DataTemplateException(ex);
        }
    }

    private List<Object> fieldValues(T entity, List<Field> fields) {
        var values = new ArrayList<Object>();
        for (var field : fields) {
            values.add(fieldValue(entity, field));
        }
        return values;
    }

    private Object fieldValue(T entity, Field field) {
        try {
            field.setAccessible(true);
            return field.get(entity);
        } catch (IllegalAccessException ex) {
            throw new DataTemplateException(ex);
        }
    }
}
