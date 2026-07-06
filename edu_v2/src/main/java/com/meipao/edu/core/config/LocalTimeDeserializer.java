package com.meipao.edu.core.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;
import java.time.LocalTime;

/**
 * LocalTime 反序列化 — 兼容 Swagger UI 对象格式和标准字符串格式。
 * 用 @JsonComponent 自动注册，不会被 JavaTimeModule 覆盖。
 */
@JsonComponent
public class LocalTimeDeserializer extends JsonDeserializer<LocalTime> {

    @Override
    public LocalTime deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        // 字符串格式 "09:00" 或 "09:00:00"
        if (node.isTextual()) {
            String text = node.asText().trim();
            if (text.length() <= 5) text += ":00";
            return LocalTime.parse(text);
        }
        // Swagger UI 对象格式 {"hour":9, "minute":0, ...}
        return LocalTime.of(
                node.has("hour") ? node.get("hour").asInt() : 0,
                node.has("minute") ? node.get("minute").asInt() : 0,
                node.has("second") ? node.get("second").asInt() : 0,
                node.has("nano") ? node.get("nano").asInt() : 0
        );
    }
}
