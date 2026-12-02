package com.railmadad.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="ai_analysis")
public class AiAnalysis {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="complaint_id",unique=true) private Complaint complaint;
 @Column(length=20) private String language;
 @Column(name="predicted_category",length=100) private String predictedCategory;
 @Column(name="predicted_subcategory",length=120) private String predictedSubcategory;
 @Column(name="extracted_train_number",length=30) private String extractedTrainNumber;
 @Column(name="extracted_pnr",length=30) private String extractedPnr;
 @Column(name="extracted_coach",length=20) private String extractedCoach;
 @Column(name="extracted_berth",length=20) private String extractedBerth;
 @Column(length=30) private String sentiment;
 @Column(name="safety_score") private double safetyScore;
 @Column(name="urgency_score") private double urgencyScore;
 @Column(name="impact_score") private double impactScore;
 @Column(name="recurrence_score") private double recurrenceScore;
 @Column(name="priority_score") private double priorityScore;
 @Column(name="recommended_priority",length=30) private String recommendedPriority;
 @Column(name="duplicate_count") private int duplicateCount;
 @Column(name="duplicate_of_id") private Long duplicateOfId;
 @Column(name="explanation",columnDefinition="TEXT") private String explanation;
 @Column(name="model_version",length=80) private String modelVersion;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @PrePersist void pre(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
 public String getLanguage(){return language;} public void setLanguage(String v){language=v;}
 public String getPredictedCategory(){return predictedCategory;} public void setPredictedCategory(String v){predictedCategory=v;}
 public String getPredictedSubcategory(){return predictedSubcategory;} public void setPredictedSubcategory(String v){predictedSubcategory=v;}
 public String getExtractedTrainNumber(){return extractedTrainNumber;} public void setExtractedTrainNumber(String v){extractedTrainNumber=v;}
 public String getExtractedPnr(){return extractedPnr;} public void setExtractedPnr(String v){extractedPnr=v;}
 public String getExtractedCoach(){return extractedCoach;} public void setExtractedCoach(String v){extractedCoach=v;}
 public String getExtractedBerth(){return extractedBerth;} public void setExtractedBerth(String v){extractedBerth=v;}
 public String getSentiment(){return sentiment;} public void setSentiment(String v){sentiment=v;}
 public double getSafetyScore(){return safetyScore;} public void setSafetyScore(double v){safetyScore=v;}
 public double getUrgencyScore(){return urgencyScore;} public void setUrgencyScore(double v){urgencyScore=v;}
 public double getImpactScore(){return impactScore;} public void setImpactScore(double v){impactScore=v;}
 public double getRecurrenceScore(){return recurrenceScore;} public void setRecurrenceScore(double v){recurrenceScore=v;}
 public double getPriorityScore(){return priorityScore;} public void setPriorityScore(double v){priorityScore=v;}
 public String getRecommendedPriority(){return recommendedPriority;} public void setRecommendedPriority(String v){recommendedPriority=v;}
 public int getDuplicateCount(){return duplicateCount;} public void setDuplicateCount(int v){duplicateCount=v;}
 public Long getDuplicateOfId(){return duplicateOfId;} public void setDuplicateOfId(Long v){duplicateOfId=v;}
 public String getExplanation(){return explanation;} public void setExplanation(String v){explanation=v;}
 public String getModelVersion(){return modelVersion;} public void setModelVersion(String v){modelVersion=v;}
}
