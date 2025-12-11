package com.crypto_flip.core.paginationhelper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PaginationAdapters {

    // PAGINATION UTILITY USED BY SPRING FRAMEWORK

    /** Deterministic default sort to avoid duplications on timestamp ties */
    private static final Sort DEFAULT_SORT =
            Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"));

    /** Cap to prevent abuse*/
    private static final int MAX_PAGE_SIZE = 35;
    private static final int DEFAULT_PAGE = 1;

   public static long resolvePage(Long requestedPage){
       long p = (requestedPage == null) ? DEFAULT_PAGE: requestedPage;
       return  Math.max(1, p);
   }

    /** Normalize page size (1..MAX_PAGE_SIZE) */
    public static long resolvePageSize(Long requestedSize) {
        long s = (requestedSize == null) ? MAX_PAGE_SIZE:requestedSize;
        if (s <= 0) return MAX_PAGE_SIZE;
        return Math.min(s, MAX_PAGE_SIZE);
    }

    /** API page is 1-based; Spring is 0-based */
    public static Pageable createPageRequest(Long page, Long pageSize) {
        long oneBasedPage  = resolvePage(page);
        long zeroBasedPage = oneBasedPage -1 ;
        long size = resolvePageSize(pageSize);

        return PageRequest.of((int) zeroBasedPage, (int) size, DEFAULT_SORT);
    }

    // in PaginationAdapters
    public static Pageable createUnsortedPageRequest(Long page, Long pageSize) {
        long oneBased = resolvePage(page);
        long zeroBased = oneBased - 1;
        long size = resolvePageSize(pageSize);
        return PageRequest.of((int) zeroBased, (int) size, Sort.unsorted());
    }

    /** Build a BasePaginationRequest from Spring's Page (your util stores total *records* in totalPage) */
    public static BasePaginationRequest fromSpringPage(Page<?> page) {
        return BasePaginationRequest.builder()
                .pageSize(page.getSize())
                .page(page.getNumber())              // Spring 0-based
                .totalPage(page.getTotalElements())  // total records
                .buttonSize(page.getSize())
                .build();
    }

    /** Convert Spring's Page into your PaginationContentResponse shell (without contents) */
    public static PaginationContentResponse toContentResponse(Page<?> page) {
        BasePaginationRequest base = fromSpringPage(page);
        PaginationContentResponse resp = PaginationContentResponse.builder().build();
        // This fills: totalRecordCount, pages, currentPage, lastShowingPage
        PaginationUtility.registerPaginationResponse(resp, base);
        return resp;
    }
}
