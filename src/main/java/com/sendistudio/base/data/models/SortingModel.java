package com.sendistudio.base.data.models;

import com.sendistudio.base.data.enums.SortDirectionEnum;

/** Sort resolved from the query; {@code sortBy} is empty when the client asked for none. */
public record SortingModel(String sortBy, SortDirectionEnum direction) {

    public boolean isActive() {
        return !sortBy.isBlank();
    }
}
