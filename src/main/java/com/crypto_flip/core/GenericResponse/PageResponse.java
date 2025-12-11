package com.crypto_flip.core.GenericResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Builder
@NoArgsConstructor
@Data
public class PageResponse {
    private int currentPage;
    private int totalPages;
    private long totalItems;
    private int  pageSize;
    private boolean hasNext;
    private boolean hasPrevious;

}
