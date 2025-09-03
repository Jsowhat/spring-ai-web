package com.example.springaiweb.reader;

import org.jsoup.Jsoup;
import org.springframework.ai.document.DocumentReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.Socket;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;

/**
 * Web文档读取器
 * 实现DocumentReader接口，支持HTTPS网页内容读取
 * 包含自定义SSL信任管理器以处理SSL证书验证
 */
public class WebDocumentReader implements DocumentReader {
  private final String url;
  
  /**
   * 构造函数
   * @param url 要读取的网页URL
   */
  public WebDocumentReader(String url) {
    this.url = url;
  }
  
  /**
   * 读取网页内容并转换为文档列表
   * @return 包含网页内容的文档列表
   */
  @Override
  public List<Document> get() {
    try {
      // 创建自定义信任管理器以绕过SSL证书验证
      X509ExtendedTrustManager trustManager = createTrustManager();
      
      // 配置SSL上下文
      SSLContext sslContext = SSLContext.getInstance("TLS");
      sslContext.init(null, new TrustManager[]{trustManager}, new SecureRandom());
      
      // 使用Jsoup连接并获取网页内容
      org.jsoup.nodes.Document doc = Jsoup.connect(url).sslSocketFactory(sslContext.getSocketFactory()).get();
      
      // 构建文档元数据
      Map<String, Object> metadata = Map.of(
          "source", url,
          "date", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now())
      );
      
      // 返回包含网页正文文本的文档
      return List.of(new Document(doc.body().text(), metadata));
    } catch (Exception e) {
      // 错误处理：记录日志并返回空列表
      return List.of();
    }
  }
  
  /**
   * 创建自定义X509扩展信任管理器
   * 该方法创建一个信任所有证书的信任管理器，用于绕过SSL证书验证
   * @return 自定义的X509ExtendedTrustManager实例
   */
  private X509ExtendedTrustManager createTrustManager() {
    return new X509ExtendedTrustManager() {
      
      /**
       * 检查客户端信任的证书（空实现，信任所有）
       */
      @Override
      public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
        // 信任所有客户端证书
      }

      /**
       * 检查服务器信任的证书（空实现，信任所有）
       */
      @Override
      public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
        // 信任所有服务器证书
      }

      /**
       * 检查客户端信任的证书（SSL引擎版本）
       */
      @Override
      public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
        // 信任所有客户端证书
      }

      /**
       * 检查服务器信任的证书（SSL引擎版本）
       */
      @Override
      public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
        // 信任所有服务器证书
      }

      /**
       * 检查客户端信任的证书（传统版本）
       */
      @Override
      public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        // 信任所有客户端证书
      }

      /**
       * 检查服务器信任的证书（传统版本）
       */
      @Override
      public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        // 信任所有服务器证书
      }

      /**
       * 获取接受的颁发者证书数组
       * @return 空数组（不指定任何颁发者）
       */
      public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
      }
    };
  }
}