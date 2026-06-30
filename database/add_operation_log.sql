-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `operator`       VARCHAR(64)  NOT NULL                COMMENT '操作人账号',
  `operator_type`  VARCHAR(16)  NOT NULL DEFAULT 'admin' COMMENT '操作人类型: admin / user',
  `module`         VARCHAR(64)  NOT NULL                COMMENT '功能模块（如：会员管理、充值管理）',
  `action`         VARCHAR(128) NOT NULL                COMMENT '操作动作（如：添加会员、删除会员）',
  `target`         VARCHAR(256)          DEFAULT NULL   COMMENT '操作对象（如会员账号、员工ID）',
  `detail`         TEXT                  DEFAULT NULL   COMMENT '详细说明',
  `ip_address`     VARCHAR(64)           DEFAULT NULL   COMMENT '操作IP地址',
  `result`         VARCHAR(16)  NOT NULL DEFAULT 'success' COMMENT '操作结果: success / fail',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  INDEX `idx_operator`    (`operator`),
  INDEX `idx_module`      (`module`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志审计表';
