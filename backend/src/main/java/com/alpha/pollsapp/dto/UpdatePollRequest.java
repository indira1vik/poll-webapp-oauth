package com.alpha.pollsapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record UpdatePollRequest(
        @NotBlank @Size(max = 500) String question,
        @NotNull @Size(max = 6) List<@NotBlank @Size(max = 200) String> newOptions
) {

}
