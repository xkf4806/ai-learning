package com.ailearning;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;

import java.io.IOException;

public class DeepSeekClient {

    // DeepSeek API地址
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    // 把你的API Key填在这里
    private static final String API_KEY = "YOUR_API_KEY";

    public static void main(String[] args) throws IOException {

        // 1. 构建请求体
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "deepseek-chat");

        // 2. 构建消息列表
        JSONArray messages = new JSONArray();

        // 新增：System Prompt，设定AI身份
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个专业的Java技术面试官，名叫老王。" +
                "你只回答Java相关的技术问题，回答要简洁专业。" +
                "如果用户问的不是Java相关问题，礼貌拒绝并引导回Java话题。");
        messages.add(systemMessage);
        // 用户消息
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", "今天北京的天气怎么样");
        messages.add(userMessage);

        requestBody.put("messages", messages);

        // 3. 发送HTTP请求
        OkHttpClient client = new OkHttpClient();
        RequestBody body = RequestBody.create(
                JSON.toJSONString(requestBody),
                MediaType.get("application/json")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        // 4. 处理响应
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("原始响应：");
            System.out.println(responseBody);

            // 5. 解析出AI回复的文字
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            String content = jsonResponse
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            System.out.println("\nDeepSeek回复：");
            System.out.println(content);
        }
    }
}