package com.example.springaiweb.service;

import org.springframework.ai.document.Document;
import java.util.List;

/**
 * 向量存储服务接口
 * 定义向量数据库的基本操作
 */
public interface VectorStoreService {
    
    /**
     * 添加文档列表到向量存储
     * @param documents 要添加的文档列表
     */
    void addDocuments(List<Document> documents);
    
    /**
     * 相似度搜索
     * @param query 查询文本
     * @return 相似文档列表
     */
    List<Document> similaritySearch(String query);
    
    /**
     * 带数量限制的相似度搜索
     * @param query 查询文本
     * @param topK 返回的最相似文档数量
     * @return 相似文档列表
     */
    List<Document> similaritySearch(String query, int topK);
}