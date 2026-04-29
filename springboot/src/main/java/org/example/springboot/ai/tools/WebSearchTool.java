package org.example.springboot.ai.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Web搜索工具（百度搜索引擎）
 */
@Slf4j
@Component
public class WebSearchTool {

    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    @Value("${search.api.key:}")
    private String apiKey;


    @Tool(description = "通过百度搜索互联网上的非遗相关最新信息，如非遗政策、传承人动态、非遗活动资讯、技艺介绍等。")
    public String searchWeb(
        @ToolParam(description = "搜索关键词，如'苏绣最新政策'、'非遗传承人名录'等") String query
    ) {
        try {
            log.info("执行Web搜索: query={}", query);
            
            if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("your-")) {
                return "Web search API is not configured.";
            }
            
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("q", query);
            paramMap.put("api_key", apiKey);
            paramMap.put("engine", "baidu");
            
            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
            JSONObject jsonObject = JSONUtil.parseObj(response);
            
            if (jsonObject.containsKey("error")) {
                return "Web search failed: " + jsonObject.getStr("error");
            }
            
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            
            if (organicResults == null || organicResults.isEmpty()) {
                return String.format("No results found for '%s'.", query);
            }
            
            int resultCount = Math.min(organicResults.size(), 5);
            
            StringBuilder result = new StringBuilder();
            result.append(String.format("Web Search Results: %s\n\n", query));
            
            for (int i = 0; i < resultCount; i++) {
                JSONObject item = organicResults.getJSONObject(i);
                String title = item.getStr("title", "No title");
                String snippet = item.getStr("snippet", item.getStr("description", "No description"));
                
                result.append(String.format("%d. %s\n", i + 1, title));
                result.append(String.format("   %s\n\n", snippet));
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("Web搜索失败: {}", e.getMessage(), e);
            return "Error searching web: " + e.getMessage();
        }
    }
}
