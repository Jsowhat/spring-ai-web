package com.example.springaiweb.service;

import com.example.springaiweb.reader.WebDocumentReader;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Web文档服务类
 * 负责网页文档的读取、文本分割和向量化存储
 * 该类是Spring的服务组件，用于处理网页内容的预处理和存储到向量数据库
 * 
 * 主要功能：
 * 1. 通过WebDocumentReader读取网页内容
 * 2. 使用TokenTextSplitter进行文本分割
 * 3. 将处理后的文档存储到向量数据库
 * 
 * @author Spring AI Web应用
 * @version 1.0
 */
@Service
public class WebDocumentService {
  
  /**
   * 向量存储服务实例
   * 用于将文档存储到向量数据库并进行相似度搜索
   */
  private final VectorStore vectorStore ;
  
  /**
   * 构造函数
   * 通过依赖注入初始化向量存储服务
   * 
   * @param vectorStore 向量存储服务实例，由Spring容器自动注入
   *                    - 类型：VectorStore接口的实现类（如MilvusVectorStore）
   *                    - 作用：提供文档的向量化存储和检索功能
   */
  public WebDocumentService(VectorStore vectorStore) {
    this.vectorStore = vectorStore;
  }

  /**
   * 保存网页文档到向量数据库
   * 完整的处理流程包括：
   * 1. 创建网页文档读取器并读取原始内容
   * 2. 使用文本分割器将大文档分割为适合处理的chunk
   * 3. 将分割后的文档添加到向量存储
   * 
   * 方法执行步骤：
   * 1. 初始化WebDocumentReader读取指定URL的网页内容
   * 2. 配置TokenTextSplitter参数：
   *    - 最大token数：1000（每个chunk的最大长度）
   *    - 重叠token数：400（chunk之间的重叠部分，避免信息丢失）
   *    - 最小chunk大小：10（过滤掉过小的文本片段）
   *    - 最大chunk大小：5000（安全上限）
   *    - 是否计数token：true（启用token计数功能）
   * 3. 应用文本分割，生成适合向量化的文档列表
   * 4. 将处理后的文档批量存储到向量数据库
   * 
   * @param url 要处理的网页URL
   *            - 格式：完整的HTTP/HTTPS URL地址
   *            - 示例："https://example.com/article"
   *            - 要求：URL必须可访问且包含文本内容
   * 
   * 异常处理：
   * - 如果URL不可访问，WebDocumentReader会返回空列表
   * - 如果文本分割失败，会抛出RuntimeException
   * - 如果向量存储操作失败，会抛出相应的异常
   * 
   * 使用示例：
   * ```java
   * webDocumentService.save("https://example.com/news");
   * ```
   */
  public void save(String url) {
    // 创建网页文档读取器实例
    // 参数：url - 要读取的网页地址
    WebDocumentReader reader = new WebDocumentReader(url);
    
    // 读取网页内容并转换为Document对象列表
    // 返回：List<Document> - 包含网页内容的文档列表
    //       每个Document包含文本内容和元数据（来源URL、抓取时间等）
    List<Document> docs = reader.get();
    
    // 创建TokenTextSplitter实例，配置文本分割参数
    // 参数说明：
    // - 1000: 最大token数，控制每个chunk的大小
    // - 400:  重叠token数，确保chunk之间有一定的上下文重叠
    // - 10:   最小chunk大小，过滤掉过小的文本片段
    // - 5000: 最大chunk大小，安全上限防止内存溢出
    // - true: 是否计数token，启用精确的token数量统计
    TokenTextSplitter splitter = new TokenTextSplitter(1000, 400, 10, 5000, true);
    
    // 应用文本分割，将大文档分割为适合处理的chunk
    // 参数：docs - 原始文档列表
    // 返回：List<Document> - 分割后的文档列表
    List<Document> result = splitter.apply(docs);
    
    // 将分割后的文档添加到向量存储
    // 操作包括：
    // 1. 文本向量化（通过配置的EmbeddingModel）
    // 2. 向量数据存储到向量数据库（如Milvus）
    // 3. 建立索引以便后续相似度搜索
    this.vectorStore.add(result);
  }
}