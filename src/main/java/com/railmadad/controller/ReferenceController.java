package com.railmadad.controller;

import com.railmadad.dto.ReferenceDtos.*;
import com.railmadad.repository.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reference")
public class ReferenceController {
    private final CategoryRepository cats;
    private final SubcategoryRepository subs;
    private final DepartmentRepository deps;

    public ReferenceController(CategoryRepository c, SubcategoryRepository s, DepartmentRepository d) {
        this.cats = c;
        this.subs = s;
        this.deps = d;
    }

    @GetMapping("/categories")
    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        return cats.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName()))
                .toList();
    }

    @GetMapping("/categories/{id}/subcategories")
    @Transactional(readOnly = true)
    public List<SubcategoryDto> sub(@PathVariable Long id) {
        return subs.findByCategoryId(id).stream()
                .map(s -> new SubcategoryDto(s.getId(), s.getName(), id))
                .toList();
    }

    @GetMapping("/departments")
    @Transactional(readOnly = true)
    public List<DepartmentDto> departments() {
        return deps.findAll().stream()
                .map(d -> new DepartmentDto(d.getId(), d.getName(), d.getDescription()))
                .toList();
    }
}
