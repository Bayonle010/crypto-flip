package com.crypto_flip.core.paginationhelper;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class PaginationUtility {

    public static long resolvePageSize(long pageSize) {
        return (pageSize > 35) ? 35l : (pageSize == 0) ? 35l : pageSize;
    }

    public static BasePaginationRequest wrapBasePagination(long page, long pageSize, long totalPage) {
        return new BasePaginationRequest(pageSize, page, 0l, totalPage, false, false, false, page, pageSize);
    }


    public static void registerPaginationRequest(BasePaginationRequest basePaginationRequest, long totalCount) {
        long totalPageCount = basePaginationRequest.getTotalPage();
        if (totalPageCount == 0) {
            totalPageCount = totalCount;
            basePaginationRequest.setTotalPage(totalPageCount);
        }
        if (basePaginationRequest.getPage() > 0) {
            basePaginationRequest.setPage(basePaginationRequest.getPage() - 1);
        }
        long page = basePaginationRequest.getPage();
        if (page > 0) {
            page = (basePaginationRequest.getPageSize() * page);
            if (page > totalPageCount) {
                page = (basePaginationRequest.getPageSize() * (basePaginationRequest.getPage() - 1));
                basePaginationRequest.setPage((basePaginationRequest.getPage() - 1));
            }
        }
        basePaginationRequest.setQueryPage(page);
    }


    public static void registerPaginationResponse(PaginationContentResponse responsePagination, BasePaginationRequest paginationRequest) {
        responsePagination.setContentList(new ArrayList<>());
        responsePagination.setTotalRecordCount(paginationRequest.getTotalPage());
        responsePagination.setPages(createPage(paginationRequest.getTotalPage(), paginationRequest.getPageSize()));
        responsePagination.setCurrentPage(paginationRequest.getPage() + 1);
        responsePagination.setLastShowingPage(computedLastPage(responsePagination.getCurrentPage(),
                responsePagination.getPages(), paginationRequest.getButtonSize()));
    }


    private static long createPage(long totalPageSize, long requestPageSize) {
        long pageSize = Math.round((totalPageSize / requestPageSize));
        if ((totalPageSize % requestPageSize) > 0) {
            pageSize += 1;
        }
        return pageSize;
    }

    private static long computedLastPage(long currentPage, long totalPageSize, long iterationCount) {
        long computedLastPage = currentPage;
        if (currentPage != totalPageSize) {
            AtomicLong pageSize = new AtomicLong(0l);
            for (long counter = currentPage; counter <= totalPageSize; counter++) {
                computedLastPage += 1;
                if (pageSize.incrementAndGet() == iterationCount) {
                    break;
                }
            }
        }
        return computedLastPage;
    }
}
