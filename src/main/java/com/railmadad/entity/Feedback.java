package com.railmadad.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="feedback")
public class Feedback {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="complaint_id",unique=true) private Complaint complaint;
 @Column(nullable=false) private Integer rating;
 @Column(columnDefinition="TEXT") private String comment;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @PrePersist void pre(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
 public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;}
 public String getComment(){return comment;} public void setComment(String v){comment=v;}
}
