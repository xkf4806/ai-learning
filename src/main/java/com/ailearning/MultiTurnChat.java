package com.ailearning;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;

import java.io.IOException;
import java.util.Scanner;

public class MultiTurnChat {

    private static final String API_URL = "https://api.deepseek.com/chat/completions";
    private static final String API_KEY = "YOUR_API_KEY";
    private static final OkHttpClient client = new OkHttpClient();

    public static void main(String[] args) throws IOException {

        // 对话历史，每轮对话都追加进来
        JSONArray messages = new JSONArray();

        // System Prompt
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content",
                "你是Java面试官老王，回答格式参考以下例子：\n\n" +
                        "问：什么是线程安全？\n" +
                        "答：线程安全指多线程环境下，共享资源的访问不会产生数据竞争或不一致问题。\n" +
                        "关键点：synchronized、volatile、原子类\n" +
                        "难度：中级\n\n" +
                        "所有回答都必须按照这个格式。"
        );
        messages.add(systemMessage);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== 开始对话，输入 exit 退出 ===");

        while (true) {
            // 读取用户输入
            System.out.print("\n你：");
            String userInput = scanner.nextLine();

            if ("exit".equalsIgnoreCase(userInput)) {
                System.out.println("对话结束");
                break;
            }

            // 把用户消息加入历史
            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", userInput);
            messages.add(userMessage);

            // 调用API
            String aiReply = chat(messages);
            System.out.println("\n老王：" + aiReply);

            // 把AI回复也加入历史，下一轮一起发过去
            JSONObject assistantMessage = new JSONObject();
            assistantMessage.put("role", "assistant");
            assistantMessage.put("content", aiReply);
            messages.add(assistantMessage);
        }
    }

    private static String chat(JSONArray messages) throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "deepseek-chat");
        requestBody.put("messages", messages);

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

        try (Response response = client.newCall(request).execute()) {
            JSONObject jsonResponse = JSON.parseObject(response.body().string());
            return jsonResponse
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        }
    }
}