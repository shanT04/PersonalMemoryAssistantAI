package com.pmaai.dto.memory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemoryRequest {

    @NotBlank
    @Size(max = 160)
    private String title;

    @NotBlank
    private String content;

    @NotBlank
    @Size(max = 255)
    private String tags;
}
