package com.frankxie.util;

/**
 * 敏感数据脱敏工具类
 *
 * 健身房管理系统里存储着大量会员的隐私信息：手机号、身份证号、邮箱、姓名等。
 * 这些信息在展示给管理人员时，不应该完整暴露——比如一个教练不需要看到会员的完整手机号，
 * 只需要确认"是不是这个人"就够了。
 *
 * 所以我写了这个工具类，对各种类型的敏感字段进行"打码"处理。
 * 打码的原则是：保留能辨识身份的部分，隐藏具体的敏感数字/字符。
 * 比如手机号保留前3后4（能看出运营商和尾号），身份证保留前4后2（能看出地区和校验位）。
 *
 * 这个类设计为纯静态工具类（构造器私有化），不需要实例化，直接调用静态方法即可。
 * 配合 @Sensitive 注解和 SensitiveJsonSerializer，可以在 JSON 序列化时自动完成脱敏，
 * 开发时只需要在实体字段上加个注解就行，非常方便。
 */
public class SensitiveUtil {

    // 私有构造器，防止被实例化——这是一个纯工具类，所有方法都是 static 的
    private SensitiveUtil() {
    }

    /**
     * 手机号脱敏：保留前3位和后4位，中间用 **** 替代
     * 
     * 为什么是前3后4？因为手机号前3位是运营商段（138=移动），后4位是常用的"尾号"，
     * 这两部分加在一起足够辨识一个人，但又不会泄露完整号码。
     * 
     * 例：13812345678 → 138****5678
     *
     * @param phone 完整的手机号字符串
     * @return 脱敏后的手机号，如果输入为空或太短则原样返回
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 身份证号脱敏：保留前4位和后2位，中间全部用 * 替代
     * 
     * 前4位包含了省市区代码，后2位是校验位，组合起来能做基本验证但不会暴露出生日期等隐私。
     * 中间被隐藏的部分包含了出生年月日和序号，这些才是最敏感的。
     * 
     * 例：440106199901011234 → 4401**************34
     *
     * @param idCard 完整的身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) return idCard;
        int prefixLen = 4;
        int suffixLen = 2;
        int maskLen = idCard.length() - prefixLen - suffixLen;
        String mask = "*".repeat(maskLen);
        return idCard.substring(0, prefixLen) + mask + idCard.substring(idCard.length() - suffixLen);
    }

    /**
     * 邮箱脱敏：@ 前保留首字符，其余用 ** 替代
     * 
     * 邮箱的用户名部分可能就是真实姓名的拼音，所以不能完整显示。
     * 但保留第一个字符和 @ 后面的域名，能让人确认"是不是我的邮箱"。
     * 
     * 例：zhangsan@example.com → z**@example.com
     *
     * @param email 完整的邮箱地址
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return email;
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) return email;
        return email.charAt(0) + "**" + email.substring(atIndex);
    }

    /**
     * 姓名脱敏：保留第一个字（姓），其余用 * 替代
     * 
     * 中国人的姓名通常2-3个字，保留姓氏能让管理员快速辨识，
     * 但隐藏名字部分保护了隐私。
     * 
     * 例：张三丰 → 张**
     *
     * @param name 完整姓名
     * @return 脱敏后的姓名
     */
    public static String maskName(String name) {
        if (name == null || name.length() <= 1) return name;
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    /**
     * 通用脱敏：只保留首尾各一个字符，中间全部打码
     * 
     * 这是一个兜底方案，当我不确定字段具体是什么类型时，就用这个最保守的策略。
     * 首尾各留一个字符，只是让人知道这个字段大概是什么样子。
     * 
     * 例：admin123 → a******3
     *
     * @param value 需要脱敏的任意字符串
     * @return 脱敏后的字符串
     */
    public static String maskGeneral(String value) {
        if (value == null || value.length() <= 2) return value;
        return value.charAt(0) + "*".repeat(value.length() - 2) + value.charAt(value.length() - 1);
    }
}
