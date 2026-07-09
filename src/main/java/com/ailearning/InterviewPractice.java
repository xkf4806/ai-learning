package com.ailearning;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;

import java.io.IOException;
import java.util.Scanner;

public class InterviewPractice {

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
                "你是一个严格的Java高级面试官，负责考察候选人的Java技术能力。\n" +
                        "你的工作流程：\n" +
                        "1. 先出一道Java技术题目\n" +
                        "2. 等候选人回答\n" +
                        "3. 对回答进行点评，格式如下：\n" +
                        "【得分】x/10\n" +
                        "【优点】...\n" +
                        "【不足】...\n" +
                        "【标准答案要点】...\n" +
                        "4. 点评完自动出下一题\n" +
                        "题目难度从简单到困难递进，涵盖JVM、集合、并发、Spring等方向。"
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