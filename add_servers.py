import mysql.connector

conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='root123',
    database='auto_ops',
    charset='utf8mb4'
)
cursor = conn.cursor()

# 创建表
create_table_sql = '''
CREATE TABLE IF NOT EXISTS sys_server (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '服务器ID',
    name VARCHAR(100) NOT NULL COMMENT '服务器名称',
    ip VARCHAR(50) NOT NULL COMMENT 'IP地址',
    port INT DEFAULT 22 COMMENT '连接端口',
    protocol VARCHAR(20) DEFAULT 'SSH' COMMENT '连接协议(SSH/RDP)',
    os VARCHAR(50) COMMENT '操作系统',
    username VARCHAR(50) COMMENT '登录账号',
    password VARCHAR(100) COMMENT '登录密码',
    status TINYINT DEFAULT 1 COMMENT '状态(1:在线, 0:离线)',
    description VARCHAR(500) COMMENT '描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_ip (ip),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务器管理表'
'''
cursor.execute(create_table_sql)
print('表创建成功')

# 插入数据
servers = [
    ('数据库服务器', '112.163.107.169', 22, 'SSH', 'Linux', 'root', 'Sjy12#$%', '院内3楼-数据库服务器'),
    ('会议系统服务器', '112.163.107.171', 43958, 'SSH', 'Linux', 'root', 'Sjy12#$%', '院内3楼-会议系统服务器'),
    ('消息队列服务器', '112.163.107.173', 43958, 'SSH', 'Linux', 'root', 'Sjy12#$%', '院内3楼-消息队列服务器'),
    ('Windows桌面服务器', '112.163.107.170', 3389, 'RDP', 'Windows', 'Administrator', 'Yqtj12#$', '院内3楼-Windows桌面服务器'),
    ('ERP服务器', '112.163.107.172', 3389, 'RDP', 'Windows', 'Administrator', '待确认', '院内3楼-ERP服务器'),
    ('数字交付服务器', '112.163.107.167', 3389, 'RDP', 'Windows', 'Administrator', '待确认', '院内3楼-数字交付服务器'),
    ('宁香数据库服务器', '122.1.11.158', 60022, 'SSH', 'Linux', 'lilei', 'Q8i&A4Yc$2', '其他业务-宁香数据库服务器'),
    ('灾害平台服务器', '122.1.16.21', 60022, 'SSH', 'Linux', 'lilei', 'aSLDJ58#H8', '其他业务-灾害平台服务器'),
]

insert_sql = '''
INSERT INTO sys_server (name, ip, port, protocol, os, username, password, status, description)
VALUES (%s, %s, %s, %s, %s, %s, %s, 1, %s)
'''

cursor.executemany(insert_sql, servers)
conn.commit()
print(f'插入了 {cursor.rowcount} 条服务器数据')

# 查询验证
cursor.execute('SELECT id, name, ip, port, protocol, os, username, status, description FROM sys_server')
results = cursor.fetchall()
print('\n服务器列表:')
print('-' * 80)
for row in results:
    print(f'ID:{row[0]} | {row[1]} | {row[2]}:{row[3]} | {row[4]} | {row[5]} | 账号:{row[6]} | 状态:{row[7]}')

cursor.close()
conn.close()
print('\n完成!')
