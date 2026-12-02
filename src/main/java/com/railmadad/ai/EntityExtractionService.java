package com.railmadad.ai;
import org.springframework.stereotype.Service;
import java.util.regex.*;
@Service
public class EntityExtractionService {
 public Result extract(String text){
  return new Result(find(text,"(?i)\\b(?:train|tr|गाड़ी|ट्रेन)\\s*[:#-]?\\s*(\\d{4,6})"),find(text,"(?i)\\b(?:pnr)\\s*[:#-]?\\s*(\\d{10})"),
   find(text,"(?i)\\b(?:coach|कोच)\\s*[:#-]?\\s*([A-Z]\\d{1,2}|\\d{1,2}[A-Z])"),find(text,"(?i)\\b(?:berth|seat|बर्थ|सीट)\\s*[:#-]?\\s*(\\d{1,3})"));
 }
 private String find(String s,String p){Matcher m=Pattern.compile(p).matcher(s);return m.find()?m.group(1):null;}
 public record Result(String trainNumber,String pnr,String coach,String berth){}
}
