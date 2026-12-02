package com.railmadad.service;
import com.railmadad.dto.AuthDtos.*;
import com.railmadad.entity.Enums.Role;
import com.railmadad.entity.User;
import com.railmadad.repository.UserRepository;
import com.railmadad.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;
@Service
public class AuthService {
 private final UserRepository repo; private final PasswordEncoder encoder; private final JwtUtil jwt;
 public AuthService(UserRepository r,PasswordEncoder e,JwtUtil j){repo=r;encoder=e;jwt=j;}
 public AuthResponse register(RegisterRequest req){
   if(repo.existsByEmail(req.email().toLowerCase())) throw new IllegalArgumentException("Email already registered");
   User u=new User();u.setFullName(req.fullName());u.setEmail(req.email().toLowerCase());u.setPassword(encoder.encode(req.password()));u.setRoles(Set.of(Role.PASSENGER));
   if(req.phone()!=null && !req.phone().isBlank()) u.setPhone(req.phone().trim());
   repo.save(u);return response(u);
 }
 public AuthResponse login(LoginRequest req){
   User u=repo.findByEmail(req.email().toLowerCase()).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));
   if(!encoder.matches(req.password(),u.getPassword())) throw new IllegalArgumentException("Invalid email or password");
   return response(u);
 }
 private AuthResponse response(User u){return new AuthResponse(jwt.generate(u.getEmail(),u.getRoles()),u.getEmail(),u.getFullName(),u.getRoles().stream().findFirst().orElse(Role.PASSENGER).name());}
}
