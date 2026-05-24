package com.pmaai.dto.search;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AiSearchRequest {

    @NotBlank
    private String query;
}
