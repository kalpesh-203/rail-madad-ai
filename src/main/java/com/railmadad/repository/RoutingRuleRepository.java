package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RoutingRuleRepository extends JpaRepository<RoutingRule,Long> {
 List<RoutingRule> findByCategoryIgnoreCaseAndActiveTrueOrderByPriorityAsc(String category);
}
