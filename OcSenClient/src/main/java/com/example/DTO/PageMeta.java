package com.example.DTO;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PageMeta {
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private int numberOfElements;
    private Object sort; // Use Object to avoid deserialization issues
}
