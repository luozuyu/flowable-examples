package org.example.flowable.vo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor(staticName = "of")
public class PageVO<T> {
    private int pageNum = 1;
    private int pageSize = 10;
    private final List<T> records;
    private final long total;
}
