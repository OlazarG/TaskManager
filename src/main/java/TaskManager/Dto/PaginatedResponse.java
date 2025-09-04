package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper class for paginated API responses that matches the required format:
 * {
 *   "data": [...],
 *   "meta": {
 *     "total": 100,
 *     "page": 2,
 *     "totalPages": 10
 *   }
 * }
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaginatedResponse<T> {

    @JsonProperty("data")
    private List<T> data;

    @JsonProperty("meta")
    private MetaData meta;

    /**
     * Creates a PaginatedResponse from a Spring Data Page object
     * @param page Spring Data Page object
     * @param <T> Type of content
     * @return PaginatedResponse with proper format
     */
    public static <T> PaginatedResponse<T> from(Page<T> page) {
        return PaginatedResponse.<T>builder()
                .data(page.getContent())
                .meta(MetaData.builder()
                        .total(page.getTotalElements())
                        .page(page.getNumber() + 1) // Spring uses 0-based, requirements expect 1-based
                        .totalPages(page.getTotalPages())
                        .build())
                .build();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetaData {
        
        @JsonProperty("total")
        private long total;
        
        @JsonProperty("page")
        private int page;
        
        @JsonProperty("totalPages")
        private int totalPages;
    }
}
