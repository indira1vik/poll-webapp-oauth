package com.alpha.pollsapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record CreatePollRequest(
        @NotBlank @Size(max = 500) String question,
        Instant closesAt,
        @NotNull @Size(min = 2, max = 6) List<@NotBlank @Size(max = 200) String> options
) {

}