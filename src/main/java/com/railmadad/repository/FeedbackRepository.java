package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface FeedbackRepository extends JpaRepository<Feedback,Long> {
 Optional<Feedback> findByComplaintId(Long complaintId);
}
