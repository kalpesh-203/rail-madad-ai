package com.railmadad.ai;
import com.railmadad.entity.Enums.PriorityLevel;
import org.springframework.stereotype.Service;
@Service
public class PriorityService {
 public Result score(double safety,double urgency,double impact,double recurrence){
   double score=.3*safety+.2*urgency+.2*impact+.3*recurrence;
   PriorityLevel p=score>=.80?PriorityLevel.CRITICAL:score>=.60?PriorityLevel.HIGH:score>=.35?PriorityLevel.MEDIUM:PriorityLevel.LOW;
   return new Result(score,p);
 }
 public record Result(double score,PriorityLevel priority){}
}
