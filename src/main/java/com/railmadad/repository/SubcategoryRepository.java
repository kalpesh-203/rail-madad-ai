package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SubcategoryRepository extends JpaRepository<Subcategory,Long> {
 Optional<Subcategory> findByNameIgnoreCaseAndCategory_NameIgnoreCase(String name,String category);
 List<Subcategory> findByCategoryId(Long categoryId);
}
