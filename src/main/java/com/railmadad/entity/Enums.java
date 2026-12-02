package com.railmadad.entity;
public final class Enums {
  private Enums(){}
  public enum Role { PASSENGER, OFFICER, ADMIN }
  public enum ComplaintStatus { SUBMITTED, UNDER_REVIEW, ASSIGNED, IN_PROGRESS, RESOLVED, SOLVED, REJECTED, CLOSED }
  public enum PriorityLevel { LOW, MEDIUM, HIGH, CRITICAL }
  public enum AttachmentType { IMAGE, DOCUMENT }
}
