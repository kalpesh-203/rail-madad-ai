package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoryRepository extends JpaRepository<Category,Long> {
 Optional<Category> findByNameIgnoreCase(String name);
}
