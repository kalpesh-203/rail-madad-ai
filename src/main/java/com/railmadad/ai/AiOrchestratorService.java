package com.railmadad.ai;
import com.railmadad.entity.*;
import com.railmadad.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AiOrchestratorService {
 private final ClassificationService classifier; private final EntityExtractionService extractor; private final SentimentService sentiment;
 private final PriorityService priority; private final EmbeddingService embedding; private final DuplicateDetectionService duplicate;
 private final AiAnalysisRepository analysisRepo; private final ComplaintRepository complaintRepo; private final CategoryRepository categoryRepo; private final SubcategoryRepository subRepo;
 public AiOrchestratorService(ClassificationService c,EntityExtractionService e,SentimentService s,PriorityService p,EmbeddingService em,DuplicateDetectionService d,AiAnalysisRepository ar,ComplaintRepository cr,CategoryRepository cat,SubcategoryRepository sr){
  classifier=c;extractor=e;sentiment=s;priority=p;embedding=em;duplicate=d;analysisRepo=ar;complaintRepo=cr;categoryRepo=cat;subRepo=sr;
 }
 @Transactional
 public AiAnalysis analyze(Long complaintId){
  Complaint c=complaintRepo.findById(complaintId).orElseThrow();
  var cl=classifier.classify(c.getDescription()); var ex=extractor.extract(c.getDescription()); var se=sentiment.analyze(c.getDescription());
  // Fix: safetyReason is now String (never null); blank means no safety override
  double safety=(se.safetyReason()!=null && !se.safetyReason().isBlank())?1.0:0.15;
  double impact=(c.getTrainNumber()!=null?0.55:0.35); double recurrence=.20;
  var pr=priority.score(safety,se.urgency(),impact,recurrence);
  c.setPriority(pr.priority()); complaintRepo.save(c);
  AiAnalysis a=analysisRepo.findByComplaintId(complaintId).orElseGet(AiAnalysis::new);
  a.setComplaint(c);a.setLanguage(cl.language());a.setPredictedCategory(cl.category());a.setPredictedSubcategory(cl.subcategory());
  a.setExtractedTrainNumber(ex.trainNumber());a.setExtractedPnr(ex.pnr());a.setExtractedCoach(ex.coach());a.setExtractedBerth(ex.berth());
  a.setSentiment(se.sentiment());a.setSafetyScore(safety);a.setUrgencyScore(se.urgency());a.setImpactScore(impact);a.setRecurrenceScore(recurrence);
  a.setPriorityScore(pr.score());a.setRecommendedPriority(pr.priority().name());a.setModelVersion("rule-baseline-v2");
  a.setExplanation(cl.explanation()+" Priority formula: 0.3 Safety + 0.2 Urgency + 0.2 Impact + 0.3 Recurrence.");
  a=analysisRepo.save(a);
  double[] vec=embedding.embed(c.getDescription());embedding.save(a.getId(),vec);
  var dup=duplicate.findSimilar(complaintId,vec);a.setDuplicateCount(dup.count());a.setDuplicateOfId(dup.duplicateOf());return analysisRepo.save(a);
 }
}
