package com.example.springaiweb.controller;

import com.example.springaiweb.service.WebDocumentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;

/**
 * Web文档处理控制器
 * 处理网页文档加载和存储的HTTP请求
 */
@RestController
@RequestMapping("/web")
public class WebController {
  private final WebDocumentService webDocumentService ;
  
  /**
   * 构造函数注入Web文档服务
   * @param webDocumentService Web文档服务实例
   */
  public WebController(WebDocumentService webDocumentService) {
    this.webDocumentService = webDocumentService;
  }

  /**
   * 加载并处理网页文档
   * @param url 要加载的网页URL
   * @return 处理结果的HTTP响应实体
   */
  @GetMapping("/load")
  public ResponseEntity<?> load(String url) {
    this.webDocumentService.save(url);
    return ResponseEntity.ok("success");
  }
}