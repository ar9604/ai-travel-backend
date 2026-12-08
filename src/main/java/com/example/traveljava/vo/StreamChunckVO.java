package com.example.traveljava.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StreamChunckVO {
    private String type = "chunk";
    private String content;

    public static StreamChunckVO of(String content) {
        return new StreamChunckVO("chunk",content);
    }

}
