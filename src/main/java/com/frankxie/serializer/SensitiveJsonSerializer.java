package com.frankxie.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.frankxie.annotation.Sensitive;
import com.frankxie.annotation.SensitiveType;
import com.frankxie.util.SensitiveUtil;

import java.io.IOException;

/**
 * 敏感数据脱敏 JSON 序列化器
 *
 * 这是整个脱敏机制的核心执行者。当 Jackson 在序列化一个对象时，
 * 遇到标注了 @Sensitive 注解的字段，就会调用这个序列化器来处理。
 *
 * 它的工作流程是这样的：
 * 1. Spring 容器启动时，Jackson 发现某些字段上有 @JsonSerialize(using = SensitiveJsonSerializer.class)
 * 2. 第一次序列化该字段时，Jackson 调用 createContextual() 方法，
 *    从字段的注解中读取出脱敏类型（PHONE、ID_CARD 等），创建一个"定制化"的序列化器实例
 * 3. 之后每次序列化这个字段时，直接调用 serialize() 方法，根据脱敏类型调用对应的脱敏策略
 *
 * 我实现了 ContextualSerializer 接口，这是让序列化器能够"感知上下文"的关键。
 * 没有它的话，序列化器不知道当前字段上标注的是哪种脱敏类型，就没法做出正确的处理。
 *
 * 为什么不直接在 getter 方法里做脱敏？因为：
 * - 有时候后端内部逻辑需要用到完整数据（比如发短信时需要完整手机号）
 * - 脱敏只应该在"数据输出给前端"的时候发生，而不是在内部流转时
 * - 用 Jackson 序列化器恰好只在 JSON 输出时生效，完美符合这个需求
 */
public class SensitiveJsonSerializer extends JsonSerializer<String>
        implements ContextualSerializer {

    // 当前字段的脱敏类型，由 createContextual() 方法在初始化时设置
    private SensitiveType sensitiveType;

    // 无参构造器，Jackson 反射创建实例时需要
    public SensitiveJsonSerializer() {
    }

    // 带参构造器，在 createContextual() 中用来创建已确定脱敏类型的实例
    public SensitiveJsonSerializer(SensitiveType sensitiveType) {
        this.sensitiveType = sensitiveType;
    }

    /**
     * 实际执行序列化的方法。
     * 当 Jackson 要把某个 String 字段写入 JSON 时，如果该字段关联了这个序列化器，就会走到这里。
     * 
     * 我在这里根据不同的敏感类型，调用 SensitiveUtil 的对应方法进行脱敏，
     * 然后把脱敏后的字符串写入 JSON 输出流。
     * 
     * 如果 sensitiveType 是 null（理论上不应该出现，但防御性编程），就原样输出不做处理。
     */
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers)
            throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        if (sensitiveType == null) {
            gen.writeString(value);
            return;
        }
        switch (sensitiveType) {
            case PHONE:
                gen.writeString(SensitiveUtil.maskPhone(value));
                break;
            case ID_CARD:
                gen.writeString(SensitiveUtil.maskIdCard(value));
                break;
            case EMAIL:
                gen.writeString(SensitiveUtil.maskEmail(value));
                break;
            case NAME:
                gen.writeString(SensitiveUtil.maskName(value));
                break;
            case GENERAL:
            default:
                gen.writeString(SensitiveUtil.maskGeneral(value));
                break;
        }
    }

    /**
     * 上下文感知方法——Jackson 在首次处理某个字段时会调用它。
     *
     * 我在这里做的事情是：从字段属性上读取 @Sensitive 注解，拿到脱敏类型，
     * 然后 new 一个新的 SensitiveJsonSerializer 实例，把脱敏类型传进去。
     * 这个新实例会被 Jackson 缓存起来，后续对同一字段的序列化都直接用它。
     *
     * 为什么要 new 新实例而不是修改当前实例的 sensitiveType？
     * 因为同一个类里可能有多个 @Sensitive 字段且类型不同，
     * 每个字段需要自己专属的序列化器实例来保存各自的脱敏类型。
     */
    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property)
            throws JsonMappingException {
        if (property != null) {
            Sensitive annotation = property.getAnnotation(Sensitive.class);
            if (annotation == null) {
                annotation = property.getContextAnnotation(Sensitive.class);
            }
            if (annotation != null) {
                return new SensitiveJsonSerializer(annotation.value());
            }
        }
        return new SensitiveJsonSerializer();
    }
}
