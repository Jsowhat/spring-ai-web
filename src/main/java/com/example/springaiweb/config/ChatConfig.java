package com.example.springaiweb.config;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.generation.augmentation.QueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

/**
 * 聊天客户端配置类
 * 配置检索增强生成(RAG)相关的组件
 */
@Configuration
public class ChatConfig {
  
  /**
   * 创建配置好的聊天客户端
   * @param builder 聊天客户端构建器
   * @param vectorStore 向量存储服务
   * @return 配置完成的ChatClient实例
   */
  @Bean
  ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore) {
    // 创建提示词模板，用于RAG查询增强
    PromptTemplate promptTemplate = new PromptTemplate("""
        上下文信息如下。
        ---------------------
        {context}
        ---------------------
        根据上下文信息且无先验知识的情况下，回答查询。
        遵循以下规则：
        1.如果答案不在上下文中，直接说明"我不知道"。
        2.避免使用"根据上下文……"或"提供的信息……"等表述。
        查询: {query}
        回答:
        """) ;
    
    // 构建查询增强器
    QueryAugmenter queryAugmenter = ContextualQueryAugmenter.builder()
        .promptTemplate(promptTemplate)
        .build();
    
    // 构建检索增强顾问
    Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .queryAugmenter(queryAugmenter)
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.40)  // 相似度阈值40%
                .topK(1)                    // 返回最相似的1个文档
                .vectorStore(vectorStore)
                .build())
        .build();

    // 组合所有顾问
    List<Advisor> advisors = List.of(new SimpleLoggerAdvisor(), retrievalAugmentationAdvisor);
    
    return builder
        .defaultAdvisors(advisors)
        .build();
  }
}