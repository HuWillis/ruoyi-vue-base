-- @since 1.0.0
-- MySQL 8.0.16+ 旧库在完成字典分类迁移后执行一次，已含此索引的库及新装跳过。
-- 先停写并备份。建索引前单独执行下列两条查询，结果均应为空。发现冲突时先确认归属。
-- DDL 隐式提交，存在重复时建索引会失败，遇错停止，不自动改名或删除记录。
-- 旧名称可能含全角空格或制表符。按保存时的规范化名称查重，保留原数据供人工核实。
SELECT tenant_id, LOWER(REGEXP_REPLACE(`name`, '^[[:space:]]+|[[:space:]]+$', '')) AS normalized_name,
       COUNT(*) AS active_count
FROM system_dict_type
WHERE deleted = 0
GROUP BY tenant_id, normalized_name
HAVING COUNT(*) > 1;

-- 核对库内已有的平台标准类型。新版本尚未入库的定义由后端在同步前按枚举预检。
SELECT d.tenant_id, d.dict_type_id, d.type AS dynamic_type, s.type AS standard_type
FROM system_dict_type d
JOIN system_dict_type s ON s.tenant_id = 0 AND s.category IN ('SYSTEM', 'BUSINESS') AND s.deleted = 0
    AND (LOWER(TRIM(d.type)) = s.type
         OR LOWER(REGEXP_REPLACE(d.name, '^[[:space:]]+|[[:space:]]+$', '')) = LOWER(s.name))
WHERE d.category = 'DYNAMIC' AND d.deleted = 0
ORDER BY d.tenant_id, d.dict_type_id;

-- 仅有效记录占用名称。允许不同租户同名，同一租户可在删除后重复使用名称。
ALTER TABLE system_dict_type
    ADD UNIQUE INDEX uk_tenant_dict_name_active (tenant_id, `name`, (IF(deleted = 0, 1, NULL)));

-- 核对名称唯一索引及其三个组成部分。回退时停写并仅移除此索引，业务数据不变。
SHOW INDEX FROM system_dict_type WHERE Key_name = 'uk_tenant_dict_name_active';
