package com.railmadad.ai;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;
@Service
public class EmbeddingService {
 private final JdbcTemplate jdbc; public static final int DIM=32;
 public EmbeddingService(JdbcTemplate j){jdbc=j;}
 public double[] embed(String text){
   double[] v=new double[DIM]; byte[] h;
   try{h=MessageDigest.getInstance("SHA-256").digest(text.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));}
   catch(Exception e){throw new IllegalStateException(e);}
   for(int i=0;i<DIM;i++){v[i]=(h[i%h.length]&255)/255.0*2-1;}
   double norm=0;for(double x:v)norm+=x*x;norm=Math.sqrt(norm);if(norm==0)norm=1;
   for(int i=0;i<DIM;i++)v[i]/=norm;return v;
 }
 /** Convert double[] to PostgreSQL vector literal: [0.1,0.2,...] with NO spaces */
 public static String toPgVector(double[] vector){
   return Arrays.stream(vector)
     .mapToObj(d->String.format(Locale.ROOT,"%.8f",d))
     .collect(Collectors.joining(",","[","]"));
 }
 public void save(Long analysisId,double[] vector){
   jdbc.update("UPDATE ai_analysis SET embedding=?::vector WHERE id=?",toPgVector(vector),analysisId);
 }
}
