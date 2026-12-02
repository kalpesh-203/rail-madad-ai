package com.railmadad.controller;
import com.railmadad.ai.AiOrchestratorService;
import com.railmadad.repository.AiAnalysisRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/ai")
public class AiController {
 private final AiOrchestratorService ai; private final AiAnalysisRepository repo;
 public AiController(AiOrchestratorService a,AiAnalysisRepository r){ai=a;repo=r;}

 @PostMapping("/analyze/{complaintId}")
 public ResponseEntity<?> analyze(@PathVariable Long complaintId){
   try{return ResponseEntity.ok(ai.analyze(complaintId));}
   catch(Exception e){return ResponseEntity.internalServerError().body(java.util.Map.of("message",e.getMessage()==null?"Analysis failed":e.getMessage()));}
 }

 @GetMapping("/analysis/{complaintId}")
 public ResponseEntity<?> get(@PathVariable Long complaintId){
   return repo.findByComplaintId(complaintId)
     .<ResponseEntity<?>>map(ResponseEntity::ok)
     .orElse(ResponseEntity.notFound().build());
 }
}
