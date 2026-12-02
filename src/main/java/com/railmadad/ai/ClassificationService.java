package com.railmadad.ai;
public interface ClassificationService {
 Result classify(String text);
 record Result(String language,String category,String subcategory,double confidence,String explanation){}
}
