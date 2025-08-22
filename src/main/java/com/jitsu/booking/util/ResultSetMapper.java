package com.jitsu.booking.util;

import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultSetMapper<T> {

    @FunctionalInterface
    interface ResultSetValueExtractor {
        Object extract(ResultSet rs, int index) throws SQLException;
    }

    private static final Map<Class<?>, ResultSetValueExtractor> TYPE_EXTRACTORS = new HashMap<>();

    static {
        TYPE_EXTRACTORS.put(int.class, ResultSet::getInt);
        TYPE_EXTRACTORS.put(Integer.class, (rs, index) -> rs.getObject(index, Integer.class));
        TYPE_EXTRACTORS.put(long.class, ResultSet::getLong);
        TYPE_EXTRACTORS.put(Long.class, (rs, index) -> rs.getObject(index, Long.class));
        TYPE_EXTRACTORS.put(String.class, ResultSet::getString);
        TYPE_EXTRACTORS.put(boolean.class, ResultSet::getBoolean);
        TYPE_EXTRACTORS.put(Boolean.class, (rs, index) -> rs.getObject(index, Boolean.class));
        TYPE_EXTRACTORS.put(LocalDate.class, (rs, index) -> rs.getObject(index, LocalDate.class));
        TYPE_EXTRACTORS.put(LocalDateTime.class, (rs, index) -> rs.getObject(index, LocalDateTime.class));
    }

    public List<T> map(ResultSet rs, Class<T> outputClass) {
        List<T> outputList = new ArrayList<>();
        try {
            if (rs == null) return outputList;

            ResultSetMetaData rsmd = rs.getMetaData();
            Method[] methods = outputClass.getMethods();

            while (rs.next()) {
                T bean = outputClass.getDeclaredConstructor().newInstance();
                for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                    String columnName = rsmd.getColumnLabel(i);
                    String setterName = "set" + toCamelCase(columnName);

                    for (Method method : methods) {
                        if (method.getName().equals(setterName)) {
                            Class<?> paramType = method.getParameterTypes()[0];

                            ResultSetValueExtractor extractor = TYPE_EXTRACTORS.getOrDefault(paramType,
                                    (resultSet, index) -> resultSet.getObject(index, paramType));
                            Object value = extractor.extract(rs, i);

                            // The driver might return null for primitives if the DB value is NULL
                            if (value != null || !paramType.isPrimitive()) {
                                method.invoke(bean, value);
                            }
                            break;
                        }
                    }
                }
                outputList.add(bean);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to map ResultSet to " + outputClass.getName(), e);
        }
        return outputList;
    }

    private String toCamelCase(String snakeCase) {
        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = false;
        for (char c : snakeCase.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else {
                if (capitalizeNext) {
                    sb.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    sb.append(c);
                }
            }
        }
        // Capitalize first letter for setter method
        String result = sb.toString();
        return Character.toUpperCase(result.charAt(0)) + result.substring(1);
    }
}