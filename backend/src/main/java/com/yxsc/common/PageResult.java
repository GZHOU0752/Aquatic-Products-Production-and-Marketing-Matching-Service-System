package com.yxsc.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private long total;
    private long pages;
    private long current;
    private long size;
    private List<T> records;

    public static <T> PageResult<T> of(long total, long current, long size, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.total = total;
        result.current = current;
        result.size = size;
        result.pages = (total + size - 1) / size;
        result.records = records;
        return result;
    }
}
