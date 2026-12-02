package com.railmadad.controller;
import com.railmadad.dto.AuthDtos.*;
import com.railmadad.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService service; public AuthController(AuthService s){service=s;}
 @PostMapping("/register") public AuthResponse register(@RequestBody @Valid RegisterRequest r){return service.register(r);}
 @PostMapping("/login") public AuthResponse login(@RequestBody @Valid LoginRequest r){return service.login(r);}
}
