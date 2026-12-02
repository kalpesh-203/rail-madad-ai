package com.railmadad.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="status_history")
public class StatusHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="complaint_id") private Complaint complaint;
 @Enumerated(EnumType.STRING) @Column(name="old_status",length=30) private Enums.ComplaintStatus oldStatus;
 @Enumerated(EnumType.STRING) @Column(name="new_status",nullable=false,length=30) private Enums.ComplaintStatus newStatus;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="changed_by") private User changedBy;
 @Column(columnDefinition="TEXT") private String note;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @PrePersist void pre(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
 public Enums.ComplaintStatus getOldStatus(){return oldStatus;} public void setOldStatus(Enums.ComplaintStatus v){oldStatus=v;}
 public Enums.ComplaintStatus getNewStatus(){return newStatus;} public void setNewStatus(Enums.ComplaintStatus v){newStatus=v;}
 public User getChangedBy(){return changedBy;} public void setChangedBy(User v){changedBy=v;}
 public String getNote(){return note;} public void setNote(String v){note=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
