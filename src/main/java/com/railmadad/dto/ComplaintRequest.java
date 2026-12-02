package com.railmadad.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ComplaintRequest(
    String email,
    @Size(max=30) String trainNumber,
    @Size(max=30) String pnr,
    @Size(max=20) String coach,
    @Size(max=20) String berth,
    @Size(max=120) String station,
    LocalDate journeyDate,
    @Size(max=10) String language,
    @NotBlank String description,
    @NotNull Long categoryId,
    Long subcategoryId
) {}