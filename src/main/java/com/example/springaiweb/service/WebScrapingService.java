package com.example.springaiweb.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * 网页抓取服务类
 * 使用Jsoup库抓取网页文本内容
 */
@Service
public class WebScrapingService {

    /**
     * 抓取指定URL的网页文本内容
     * @param url 要抓取的网页URL
     * @return 网页的纯文本内容
     * @throws IOException 当网络连接或读取失败时抛出
     */
    public String scrapeWebPage(String url) throws IOException {
        Document doc = Jsoup.connect(url).get();
        return doc.text();
    }
}