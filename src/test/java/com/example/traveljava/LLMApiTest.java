package com.example.traveljava;

import okhttp3.*;

public class LLMApiTest {

    public static void main(String[] args) throws Exception {
        // 密钥从环境变量读取，避免写死在代码里传到仓库
        String apiKey = System.getenv("LLM_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("❌ 未设置环境变量 LLM_API_KEY，无法测试");
            return;
        }
        String baseUrl = "https://open.bigmodel.cn/api/paas/v4";
        String model = "glm-5.3-flash";

        String jsonBody = "{"
                + "\"model\":\"" + model + "\","
                + "\"stream\":false,"
                + "\"messages\":["
                + "{\"role\":\"user\",\"content\":\"你好，回复一句话测试\"}"
                + "],"
                + "\"temperature\":0.7"
                + "}";

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        Request request = new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json;charset=utf-8")))
                .build();

        System.out.println("===== 请求URL =====");
        System.out.println(baseUrl + "/chat/completions");
        System.out.println();

        try (Response response = client.newCall(request).execute()) {
            int code = response.code();
            String body = response.body() != null ? response.body().string() : "(null)";

            System.out.println("===== HTTP状态码 =====");
            System.out.println(code);
            System.out.println();

            System.out.println("===== 完整响应 =====");
            System.out.println(body);
            System.out.println();

            if (response.isSuccessful()) {
                if (body.contains("\"error\"")) {
                    System.out.println("❌ API返回了业务错误！");
                } else {
                    System.out.println("✅ API调用成功！");
                }
            } else {
                System.out.println("❌ HTTP请求失败！");
            }
        } catch (Exception e) {
            System.out.println("❌ 异常：" + e.getMessage());
            e.printStackTrace();
        }
    }
}