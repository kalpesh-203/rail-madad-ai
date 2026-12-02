package com.railmadad.entity;
import jakarta.persistence.*;
@Entity @Table(name="routing_rules")
public class RoutingRule {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String category;
 @Column(name="subcategory",length=120) private String subcategory;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="department_id") private Department department;
 @Column(nullable=false) private int priority;
 @Column(nullable=false) private boolean active=true;
 public Long getId(){return id;} public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getSubcategory(){return subcategory;} public void setSubcategory(String v){subcategory=v;}
 public Department getDepartment(){return department;} public void setDepartment(Department v){department=v;}
 public int getPriority(){return priority;} public void setPriority(int v){priority=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
