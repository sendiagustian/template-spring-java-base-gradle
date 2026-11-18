package com.sendistudio.base.data.models;

import java.util.List;

/** One page returned by a service: the items plus the paging metadata the controller puts in {@code meta}. */
public record PageResultModel<T>(List<T> items, PagingModel meta) {
}
