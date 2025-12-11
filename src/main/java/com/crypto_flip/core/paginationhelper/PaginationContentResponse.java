package com.crypto_flip.core.paginationhelper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(callSuper = false)
public class PaginationContentResponse {

    @JsonProperty("current_page")
    private long currentPage;

    @JsonProperty("pages")
    private long pages;

    @JsonProperty("lastShowing")
    private long lastShowingPage;

    @JsonProperty("total_record_count")
    private long totalRecordCount;

    @JsonProperty("currentLastRecord")
    private UUID currentLastRecord;

    @JsonProperty("contents")
    @Builder.Default
    private List<Object> contentList = new ArrayList<>();
}
