package com.railmadad.dto;

public final class ReferenceDtos {
    private ReferenceDtos() {}

    public record CategoryDto(Long id, String name) {}

    public record SubcategoryDto(Long id, String name, Long categoryId) {}

    public record DepartmentDto(Long id, String name, String description) {}
}
