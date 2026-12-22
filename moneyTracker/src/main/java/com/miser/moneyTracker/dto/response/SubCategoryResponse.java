package com.miser.moneyTracker.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(name = "SubCategory")
public record SubCategoryResponse(Long id, String name) {
}
