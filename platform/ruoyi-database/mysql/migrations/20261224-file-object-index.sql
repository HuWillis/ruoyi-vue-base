-- RuoYi Vue Base 1.0.0，MySQL 8.0.16+。仅适用于已有库完成租户及业务主键迁移后。
-- 新装或已存在等价索引时跳过。先在副本验证，停写、备份，再在目标库执行一次。
-- DDL 隐式提交，遇错停止。回退时仅对本次新增的索引执行 ALTER TABLE infra_file DROP INDEX idx_config_id_path。
-- @since 1.0.0

-- 先单独检查文件元数据表的索引。前两列为 config_id、path 且 sub_part 均为空时跳过。同名异构时停止核对。
SELECT index_name, seq_in_index, column_name, sub_part, non_unique
FROM information_schema.statistics
WHERE table_schema = DATABASE() AND table_name = 'infra_file'
ORDER BY index_name, seq_in_index;

-- 同一存储配置下的完整路径用于锁定对象引用。保留历史共享路径，不对文件记录加唯一约束。
ALTER TABLE infra_file ADD INDEX idx_config_id_path (config_id, `path`);

-- 核对两列的顺序和非唯一属性，预期依次返回 config_id、path，non_unique 均为 1。
SELECT seq_in_index, column_name, non_unique
FROM information_schema.statistics
WHERE table_schema = DATABASE() AND table_name = 'infra_file' AND index_name = 'idx_config_id_path'
ORDER BY seq_in_index;
