package com.railmadad.ai;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class SentimentService {
 public Result analyze(String text){
   String t=text.toLowerCase(Locale.ROOT);
   if(t.matches(".*(fire|smoke|आग|धुआं|explosion|विस्फोट|attack|हमला|danger|खतरा).*"))
     return new Result("NEGATIVE",1.0,"Safety-keyword override");
   int neg=count(t,List.of("bad","dirty","worst","angry","unsafe","theft","broken","गंदा","खराब","चोरी","असुरक्षित","गुस्सा"));
   int pos=count(t,List.of("good","thank","thanks","helpful","अच्छा","धन्यवाद"));
   String s=neg>pos?"NEGATIVE":pos>neg?"POSITIVE":"NEUTRAL";
   return new Result(s,Math.min(1.0,0.35+Math.max(neg,pos)*0.12),"");
 }
 private int count(String s,List<String> ks){int n=0;for(String k:ks)if(s.contains(k))n++;return n;}
 public record Result(String sentiment,double urgency,String safetyReason){}
}
