package com.frankxie.pojo;

import java.util.Date;

/**
 * 操作日志实体类
 *
 * 在一个多人使用的管理系统中，记录"谁在什么时候做了什么"是非常重要的。
 * 这个类就是我用来做操作审计的——每当有人在系统中执行了关键操作
 * （增删改会员、修改课程、调整设备信息等），系统都会自动记录一条日志。
 *
 * 这些日志有两个主要用途：
 * 1. 安全审计：如果出了问题，可以追溯是谁做的操作，什么时候做的
 * 2. 行为分析：了解系统的使用频率，哪些功能用得多，哪些基本没人用
 *
 * 日志记录的维度比较全面：
 * - 操作人（operator）：谁做的
 * - 模块（module）：在哪个功能模块里
 * - 动作（action）：做了什么操作（新增/修改/删除/查询）
 * - 对象（target）：操作的目标是什么（比如会员账号、课程ID）
 * - 结果（result）：操作成功了还是失败了
 * - IP地址（ipAddress）：从哪里发起的操作
 *
 * 用 Long 类型作为主键 ID 而不是 Integer，是因为操作日志量很大，
 * Integer 的最大值只有约21亿，而日志量增长很快，用 Long 更安全。
 */
public class OperationLog {

    // 日志ID，主键自增。用 Long 是因为日志量大，Integer 可能不够用
    private Long id;
    // 操作人账号，通过 JWT Token 解析获得
    private String operator;
    // 操作人类型：admin（管理员）/ user（普通会员）
    private String operatorType;
    // 功能模块：会员管理、课程管理、器材管理、财务管理等
    private String module;
    // 操作动作：新增、修改、删除、查询、登录、登出等
    private String action;
    // 操作对象：具体操作的目标标识，如会员账号、课程ID
    private String target;
    // 详细说明：更具体的操作描述，比如"修改了会员张三的手机号"
    private String detail;
    // 操作发起的IP地址，用于安全审计和异常登录检测
    private String ipAddress;
    // 操作结果：success（成功）/ fail（失败）
    private String result;
    // 操作时间
    private Date createTime;

    public OperationLog() {
    }

    /**
     * 快捷构造器，创建日志记录时使用。
     * createTime 默认设为当前时间，ipAddress 由调用方单独设置。
     */
    public OperationLog(String operator, String operatorType, String module,
                        String action, String target, String detail, String result) {
        this.operator = operator;
        this.operatorType = operatorType;
        this.module = module;
        this.action = action;
        this.target = target;
        this.detail = detail;
        this.result = result;
        this.createTime = new Date();
    }

    // ==================== Getter / Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getOperatorType() { return operatorType; }
    public void setOperatorType(String operatorType) { this.operatorType = operatorType; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "OperationLog{" +
                "id=" + id +
                ", operator='" + operator + '\'' +
                ", operatorType='" + operatorType + '\'' +
                ", module='" + module + '\'' +
                ", action='" + action + '\'' +
                ", target='" + target + '\'' +
                ", result='" + result + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}
