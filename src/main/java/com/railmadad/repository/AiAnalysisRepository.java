package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AiAnalysisRepository extends JpaRepository<AiAnalysis,Long> {
 Optional<AiAnalysis> findByComplaintId(Long complaintId);
}
