package com.example.traveljava.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class LLMUtils {
    private String apiKey;
    private String baseUrl;
    private String model;
    private OkHttpClient okHttpClient;
    private ObjectMapper objectMapper = new ObjectMapper();

    public LLMUtils(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    //旅游推荐接口
    public String chat(String systemPrompt,String userPrompt) throws IOException {
        String requestBody = buildRequestBody(systemPrompt,userPrompt,false);
        //创建网络请求
        Request request = new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .addHeader("Content-Type","application/json")
                .addHeader("Authorization","Bearer " + apiKey)
                .post(RequestBody.create(requestBody, MediaType.parse("application/json;charset=utf-8")))
                .build();
        try (Response response = okHttpClient.newCall(request).execute()){
            if (!response.isSuccessful()){
                throw new IOException("大模型调用异常 " + response.code());
            }
            //读取响应体
            String responseBody = response.body().string();
            return responseBody;
        } catch (IOException e) {
            throw new IOException("大模型调用异常",e);
        }
    }

    //模型返回数据处理
    public  String extractContent(String responseBody) throws JsonProcessingException {
        JsonNode node = objectMapper.readTree(responseBody);
        JsonNode choices = node.get("choices");
        if (choices.isArray() && choices.size() > 0){
            return choices.get(0).get("message").get("content").asText();
        }
        return "";
    }



    public String buildRequestBody(String systemPrompt,String userPrompt, boolean stream){
        StringBuffer requestBody = new StringBuffer();
        requestBody.append("{\"model\":\"" + model + "\",");
        requestBody.append("\"stream\":" + stream + ",");
        requestBody.append("\"messages\":[");
        if (systemPrompt != null && !systemPrompt.isEmpty()){
            requestBody.append("{\"role\":\"system\",\"content\":\"" + systemPrompt + "\"},");
        }
        if (userPrompt != null && !userPrompt.isEmpty()){
            requestBody.append("{\"role\":\"user\",\"content\":\"" + escapeJson(userPrompt) + "\"}");
        }
        requestBody.append("],");
        requestBody.append("\"temperature\":0.7");
        requestBody.append("}");
        return requestBody.toString();
    }

    //json字符串转义方法
    public String escapeJson(String str){
        if (str== null || str.isEmpty()){
            return "";
        }
        return str.replace("\\","\\\\")//转义反斜杠
                .replace("\"","\\\"")//转义双引号
                .replace("\n","\\n")//转义换行符
                .replace("\r","\\r")//转义回车符
                .replace("\t","\\t")//转义制表符
                .replace("\f","\\f");//转义换页符

    }

    public String chatStream(String systemPrompt, String userPrompt, Consumer<String> callback) throws IOException {
        String requestBody = buildRequestBody(systemPrompt, userPrompt, true);
        Request request = new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Accept", "text/event-stream")
                .post(RequestBody.create(requestBody, MediaType.parse("application/json;charset=utf-8")))
                .build();

        StringBuilder fullContent = new StringBuilder();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("大模型调用异常 " + response.code());
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body().byteStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data:")) {
                        String json = line.substring(6);
                        if ("[DONE]".equals(json)) {
                            break;
                        }
                        String content = parseStreamContent(json);
                        if (content != null && !content.isEmpty()) {
                            fullContent.append(content);
                            if (callback != null) {
                                callback.accept(content);
                            }
                        }
                    }
                }
            }
        }
        return fullContent.toString();
    }

    // 大模型返回对话流数据处理函数
    private String parseStreamContent(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode delta = choices.get(0).path("delta");
                return delta.path("content").asText("");
            }
        } catch (Exception e) {
            System.out.println("解析流式数据失败: {}" + e.getMessage());
        }
        return null;
    }




}