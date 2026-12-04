
package com.jcaa.usersmanagement.domain.model;

import java.util.List;

public record QueryResult(
        String name,
        List<String> columns,
        List<List<Object>> rows
) {

    public int rowCount() {
        return rows.size();
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }
}
