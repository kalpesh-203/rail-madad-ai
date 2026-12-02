package com.railmadad.ai;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class DuplicateDetectionService {
 private final JdbcTemplate jdbc;
 public DuplicateDetectionService(JdbcTemplate j){jdbc=j;}
 public Result findSimilar(Long complaintId,double[] vector){
   // Use EmbeddingService.toPgVector for correct PostgreSQL vector literal format
   String pg=EmbeddingService.toPgVector(vector);
   List<Map<String,Object>> rows=jdbc.queryForList("""
     SELECT aa.complaint_id, 1 - (aa.embedding <=> ?::vector) AS similarity
     FROM ai_analysis aa WHERE aa.embedding IS NOT NULL AND aa.complaint_id<>?
     ORDER BY aa.embedding <=> ?::vector LIMIT 5
   """,pg,complaintId,pg);
   long duplicateOf=0; int count=0; double best=0;
   for(var r:rows){double sim=((Number)r.get("similarity")).doubleValue();if(sim>=.92){count++;if(sim>best){best=sim;duplicateOf=((Number)r.get("complaint_id")).longValue();}}}
   return new Result(count,duplicateOf==0?null:duplicateOf,best);
 }
 public record Result(int count,Long duplicateOf,double bestSimilarity){}
}
