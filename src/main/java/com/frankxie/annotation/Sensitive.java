package com.frankxie.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.frankxie.serializer.SensitiveJsonSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 敏感字段脱敏注解
 *
 * 我设计这个注解是为了让敏感数据的脱敏处理变得更优雅、更自动化。
 * 在实体类的敏感字段上标注这个注解，当对象被序列化为 JSON 返回给前端时，
 * Jackson 会自动调用我配套写的 SensitiveJsonSerializer 进行脱敏处理。
 *
 * 这样做的好处是：
 * 1. 业务代码里不用到处写 SensitiveUtil.maskPhone(xxx) 这种调用
 * 2. 脱敏逻辑集中管理，修改脱敏规则只需要改一个地方
 * 3. 一目了然——看到字段上有 @Sensitive(PHONE) 就知道这个字段会被打码
 *
 * 使用示例：
 * <pre>
 *   @Sensitive(SensitiveType.PHONE)
 *   private String memberPhone;  // JSON 序列化时会变成 138****5678
 *
 *   @Sensitive(SensitiveType.ID_CARD)
 *   private String idCard;       // JSON 序列化时会变成 4401**************34
 * </pre>
 *
 * 技术细节：
 * - @Target(ElementType.FIELD) 表示只能标注在字段上
 * - @Retention(RetentionPolicy.RUNTIME) 表示注解在运行时也保留，这样 Jackson 才能读取到
 * - @JacksonAnnotationsInside 是一个"复合注解"标记，表示这个注解本身包含了其他 Jackson 注解
 * - @JsonSerialize 指定了使用 SensitiveJsonSerializer 来处理序列化
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveJsonSerializer.class)
public @interface Sensitive {
    /**
     * 指定敏感数据的类型，不同类型有不同的脱敏规则。
     * 比如手机号是前3后4，身份证是前4后2，具体规则在 SensitiveUtil 里定义。
     */
    SensitiveType value();
}
