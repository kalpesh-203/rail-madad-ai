package com.railmadad.dto;
public final class AuthDtos {
 private AuthDtos(){}
 public record RegisterRequest(String fullName,String email,String password,String phone){}
 public record LoginRequest(String email,String password){}
 public record AuthResponse(String token,String email,String fullName,String role){}
}
