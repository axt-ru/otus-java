package ru.otus.jdbc.mapper;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

public class EntitySQLMetaDataImpl implements EntitySQLMetaData {

    private final String selectAllSql;
    private final String selectByIdSql;
    private final String insertSql;
    private final String updateSql;

    public EntitySQLMetaDataImpl(EntityClassMetaData<?> entityClassMetaData) {
        if (entityClassMetaData == null) {
            throw new IllegalArgumentException("Метаданные класса не могут быть null");
        }
        var tableName = entityClassMetaData.getName();
        var idColumn = entityClassMetaData.getIdField().getName();
        var allColumns = columnNames(entityClassMetaData.getAllFields());
        var columnsWithoutId = entityClassMetaData.getFieldsWithoutId();

        this.selectAllSql = "select %s from %s".formatted(allColumns, tableName);
        this.selectByIdSql = "%s where %s = ?".formatted(selectAllSql, idColumn);
        this.insertSql = "insert into %s(%s) values (%s)"
                .formatted(tableName, columnNames(columnsWithoutId), placeholders(columnsWithoutId.size()));
        this.updateSql = "update %s set %s where %s = ?".formatted(tableName, setClause(columnsWithoutId), idColumn);
    }

    private static String columnNames(List<Field> fields) {
        return fields.stream().map(Field::getName).collect(Collectors.joining(", "));
    }

    private static String placeholders(int count) {
        return String.join(", ", java.util.Collections.nCopies(count, "?"));
    }

    private static String setClause(List<Field> fields) {
        return fields.stream().map(field -> field.getName() + " = ?").collect(Collectors.joining(", "));
    }

    @Override
    public String getSelectAllSql() {
        return selectAllSql;
    }

    @Override
    public String getSelectByIdSql() {
        return selectByIdSql;
    }

    @Override
    public String getInsertSql() {
        return insertSql;
    }

    @Override
    public String getUpdateSql() {
        return updateSql;
    }
}
