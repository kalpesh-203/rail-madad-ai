package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AttachmentRepository extends JpaRepository<Attachment,Long> {
 List<Attachment> findByComplaintId(Long complaintId);
}
