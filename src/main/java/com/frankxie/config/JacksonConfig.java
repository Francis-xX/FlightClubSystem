package com.frankxie.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson JSON 序列化/反序列化配置类
 *
 * 这个配置主要是为了解决 Java 8 时间类型（LocalDate、LocalDateTime）在 JSON 转换时的格式问题。
 * 默认情况下，Jackson 对 LocalDateTime 的序列化会输出成数组形式，比如 [2024,1,15,10,30,0]，
 * 这对前端来说根本没法用。所以我在这里自定义了时间类型的序列化和反序列化格式。
 *
 * 为什么反序列化和序列化用了不同的日期时间格式？
 * - 前端传给后端的时间通常是 ISO 格式的 "2024-01-15T10:30:00"（带 T 分隔符）
 * - 后端返回给前端的时间我希望是更易读的 "2024-01-15 10:30:00"（用空格分隔）
 * 这样前端显示的时候就不用再做额外的格式转换了。
 */
@Configuration
public class JacksonConfig {

    // 反序列化格式：前端传入的日期时间字符串格式，带 T 分隔符，符合 ISO 标准
    private static final DateTimeFormatter DATE_TIME_DESERIALIZER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    // 序列化格式：后端返回给前端的日期时间格式，用空格分隔，更方便展示
    private static final DateTimeFormatter DATE_TIME_SERIALIZER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    // 纯日期格式：会员卡开始/结束日期之类的场景只需要日期部分
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 创建自定义的 ObjectMapper Bean，并标记为 @Primary，替换掉 Spring Boot 默认的那个。
     *
     * 这里我注册了一个 JavaTimeModule，把 LocalDate 和 LocalDateTime 的序列化/反序列化策略都定制好了。
     * 之后系统中所有涉及 JSON 转换的地方（Controller 返回值、@RequestBody 参数解析等）都会自动使用这套规则。
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule module = new JavaTimeModule();
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_TIME_DESERIALIZER));
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_SERIALIZER));
        module.addDeserializer(LocalDate.class, new LocalDateDeserializer(DATE_FORMATTER));
        module.addSerializer(LocalDate.class, new LocalDateSerializer(DATE_FORMATTER));
        mapper.registerModule(module);
        return mapper;
    }
}
