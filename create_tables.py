import mysql.connector

conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='root123',
    database='auto_ops',
    charset='utf8mb4'
)
cursor = conn.cursor()

# 创建定时任务表
cursor.execute('''
CREATE TABLE IF NOT EXISTS sys_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(50) NOT NULL COMMENT '任务类型：shell/python/sql/http',
    cron_expression VARCHAR(100) NOT NULL COMMENT 'Cron表达式',
    command TEXT COMMENT '执行命令或脚本内容',
    params TEXT COMMENT '任务参数，JSON格式',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    description VARCHAR(500) COMMENT '任务描述',
    last_execute_time DATETIME COMMENT '上次执行时间',
    next_execute_time DATETIME COMMENT '下次执行时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_task_name (task_name),
    INDEX idx_status (status),
    INDEX idx_task_type (task_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务表'
''')

# 创建脚本表
cursor.execute('''
CREATE TABLE IF NOT EXISTS sys_script (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '脚本ID',
    script_name VARCHAR(100) NOT NULL COMMENT '脚本名称',
    script_type VARCHAR(50) NOT NULL COMMENT '脚本类型：shell/bash/python/powershell/sql',
    content LONGTEXT NOT NULL COMMENT '脚本内容',
    description VARCHAR(500) COMMENT '脚本描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_script_name (script_name),
    INDEX idx_status (status),
    INDEX idx_script_type (script_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='脚本表'
''')

conn.commit()

# 验证
cursor.execute("SHOW TABLES FROM auto_ops LIKE 'sys_%'")
print('已创建的表:')
for row in cursor.fetchall():
    print(f'  - {row[0]}')

cursor.close()
conn.close()
print('数据库表创建完成!')
