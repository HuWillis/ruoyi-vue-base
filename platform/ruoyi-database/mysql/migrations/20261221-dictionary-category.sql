-- @since 1.0.0
-- 仅用于已完成 20261217-dictionary.sql 且尚无 category 列的旧库。新装跳过。
-- 停写并备份后执行一次。MySQL DDL 隐式提交，遇错即停。已有动态类型与旧逻辑删除记录保持原值。
-- 只新增分类字段，平台标准类型和选项在新版后端首次启动时由枚举同步。
ALTER TABLE system_dict_type
    ADD COLUMN `category` varchar(16) NOT NULL DEFAULT 'DYNAMIC' COMMENT '字典分类 SYSTEM、BUSINESS、DYNAMIC' AFTER type;

-- 启动前计数应为 0。未迁移的标准类型由后端在同步时检测。
SELECT COUNT(*) AS invalid_type_categories FROM system_dict_type WHERE category <> 'DYNAMIC';
