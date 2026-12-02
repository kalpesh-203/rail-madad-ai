package com.railmadad.ai;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class RuleBasedClassificationService implements ClassificationService {
 private static final Map<String,List<String>> HINDI=Map.of(
   "Cleanliness",List.of("गंदगी","साफ","कचरा","बदबू","toilet","शौचालय"),
   "Security",List.of("सुरक्षा","चोरी","मारपीट","असुरक्षित","police"),
   "Food",List.of("खाना","भोजन","food","catering","meal"),
   "Medical",List.of("बीमार","मेडिकल","डॉक्टर","चोट","ambulance"),
   "Coach / Seat",List.of("सीट","बर्थ","कोच","seat","berth","coach"),
   "Water / Toilet",List.of("पानी","water","toilet","washroom"),
   "Electrical",List.of("बिजली","पंखा","लाइट","fan","light","charging")
 );
 private static final Map<String,List<String>> EN=Map.of(
   "Cleanliness",List.of("dirty","clean","garbage","waste","smell","cleanliness"),
   "Security",List.of("security","theft","stolen","fight","unsafe","harassment"),
   "Food",List.of("food","meal","catering","restaurant"),
   "Medical",List.of("sick","medical","doctor","injury","ambulance"),
   "Coach / Seat",List.of("seat","berth","coach","broken seat"),
   "Water / Toilet",List.of("water","toilet","washroom","tap"),
   "Electrical",List.of("electricity","fan","light","charging","socket")
 );
 public Result classify(String text){
   String t=text.toLowerCase(Locale.ROOT); String lang=t.matches(".*[\\u0900-\\u097F].*")?"HI":"EN";
   Map<String,List<String>> map=lang.equals("HI")?HINDI:EN; String best="Other";int hits=0;String sub="General";
   for(var e:map.entrySet()){int h=0;for(String k:e.getValue())if(t.contains(k.toLowerCase(Locale.ROOT)))h++;if(h>hits){hits=h;best=e.getKey();}}
   if(best.equals("Cleanliness")) sub=t.contains("toilet")||t.contains("washroom")?"Toilet cleanliness":"Coach cleanliness";
   else if(best.equals("Security")) sub=t.contains("theft")||t.contains("चोरी")?"Theft":"Safety/security";
   else if(best.equals("Coach / Seat")) sub="Seat/berth/coach issue";
   else if(best.equals("Food")) sub="Food/catering";
   double confidence=hits==0?0.35:Math.min(0.95,0.55+0.12*hits);
   return new Result(lang,best,sub,confidence,"Keyword baseline; replaceable with a production model.");
 }
}
