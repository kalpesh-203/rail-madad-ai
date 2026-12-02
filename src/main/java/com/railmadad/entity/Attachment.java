package com.railmadad.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="attachments")
public class Attachment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="complaint_id") private Complaint complaint;
 @Column(nullable=false,length=255) private String fileName;
 @Column(nullable=false,length=100) private String contentType;
 @Column(nullable=false,length=1000) private String storagePath;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Enums.AttachmentType type;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @PrePersist void pre(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
 public String getFileName(){return fileName;} public void setFileName(String v){fileName=v;}
 public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
 public String getStoragePath(){return storagePath;} public void setStoragePath(String v){storagePath=v;}
 public Enums.AttachmentType getType(){return type;} public void setType(Enums.AttachmentType v){type=v;}
}
