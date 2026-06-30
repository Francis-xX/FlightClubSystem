package com.frankxie.pojo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 财务记录实体类
 *
 * 让管理员能够清楚地了解资金流向，为经营决策提供数据支撑。
 *
 * 每条财务记录都分类记录了：
 * - 是收入还是支出（recordType）
 * - 属于哪个业务类别（category）：会员充值、私教课收入、器材采购、员工工资等
 * - 具体金额是多少
 * - 这笔钱和谁有关（relatedAccount）：比如会员充值关联会员账号，工资支出关联员工工号
 * - 是谁录入的这条记录（operator）：便于追溯和审计
 *
 * 金额字段用 BigDecimal 而不是 Double，是因为财务计算对精度要求很高，
 * Double 的浮点数精度问题可能导致"差几分钱"的情况，这在财务上是不能接受的。
 */
public class FinanceRecord {

    // 记录ID，主键自增
    private Integer recordId;
    // 发生日期，便于按日/月/年统计
    private LocalDate recordDate;
    // 收支类型：收入 / 支出
    private String recordType;
    // 业务类别：会员充值、私教课、器材采购、员工工资、水电费、设备维护等
    private String category;
    // 金额，使用 BigDecimal 保证精度
    private BigDecimal amount;
    // 描述/备注，记录这笔钱的具体用途或来源
    private String description;
    // 关联账号：比如会员充值时关联会员账号，发工资时关联员工工号
    private String relatedAccount;
    // 操作人：谁录入的这条记录，用于审计追溯
    private String operator;
    // 记录创建时间
    private LocalDateTime createdAt;

    public FinanceRecord() {}

    // ==================== Getter / Setter ====================

    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRelatedAccount() { return relatedAccount; }
    public void setRelatedAccount(String relatedAccount) { this.relatedAccount = relatedAccount; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
