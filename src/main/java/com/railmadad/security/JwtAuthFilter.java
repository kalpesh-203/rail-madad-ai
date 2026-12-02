package com.railmadad.security;
import com.railmadad.entity.User;
import com.railmadad.repository.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
 private final JwtUtil jwt; private final UserRepository users;
 public JwtAuthFilter(JwtUtil jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
   String h=req.getHeader("Authorization");
   if(h!=null && h.startsWith("Bearer ")){
     String token=h.substring(7);
     try{
       if(jwt.valid(token)){
         String email=jwt.extractUsername(token); User u=users.findByEmail(email).orElse(null);
         if(u!=null && u.isEnabled()){
           var auth=new UsernamePasswordAuthenticationToken(email,null,u.getRoles().stream().map(r->new SimpleGrantedAuthority("ROLE_"+r.name())).toList());
           SecurityContextHolder.getContext().setAuthentication(auth);
         }
       }
     }catch(Exception ignored){}
   }
   chain.doFilter(req,res);
 }
}
