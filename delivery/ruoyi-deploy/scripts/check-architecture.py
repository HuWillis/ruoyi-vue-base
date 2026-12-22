#!/usr/bin/env python3
"""检查 Java 包路径、模块依赖、控制器命名、标准字典及应用表租户归属，仅读取源码及 DDL。

@author HuWillis
@since 1.0.0
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[3]
BACKEND = ROOT / 'platform/ruoyi-backend'
PACKAGE = re.compile(r'^package\s+([\w.]+)\s*;', re.MULTILINE)
IMPORT = re.compile(r'^import\s+(?:static\s+)?(com\.ruoyi\.[\w.*]+)\s*;', re.MULTILINE)
MODULES = {'ruoyi-common': 'common', 'ruoyi-module-system': 'system',
           'ruoyi-module-infra': 'infra', 'ruoyi-module-bpm': 'workflow', 'ruoyi-server': 'server'}
FEATURE_MODULES = {'system', 'infra', 'workflow'}


PLATFORM_TABLES = {'system_tenant', 'system_tenant_package', 'system_menu'}


def check_tenant_tables(errors):
    """核对应用实体、表结构和平台表清单，跳过引擎自管表。

    @since 1.0.0
    """
    ddl = '\n'.join((ROOT / 'platform/ruoyi-database/mysql' / name).read_text() for name in ('01-core.sql', '02-bpm.sql'))
    tables = dict(re.findall(r'CREATE TABLE `((?:infra|system|bpm)_\w+)`\s*\((.*?)\n\)', ddl, re.S | re.I))
    mapped = set()
    for path in BACKEND.glob('ruoyi-module-*/src/main/java/**/model/entity/*DO.java'):
        source = path.read_text()
        table = re.search(r'@TableName\(\s*(?:value\s*=\s*)?"(\w+)"', source)
        if not table or table[1] not in tables:
            errors.append(f'{path.name}: missing application table or explicit mapping')
            continue
        name = table[1]
        mapped.add(name)
        # 表名前缀不参与主键命名，system_users 沿用单数业务名。
        key = 'user_id' if name == 'system_users' else name.split('_', 1)[1] + '_id'
        field = re.sub(r'_(\w)', lambda match: match[1].upper(), key)
        body = tables[name]
        if not re.search(rf'PRIMARY KEY\s*\(`{key}`\)', body, re.I) or not re.search(
                rf'^\s*`{key}`\s+bigint(?:\(\d+\))?(?: unsigned)? NOT NULL\b', body, re.M | re.I
        ) or 'AUTO_INCREMENT' in body.upper():
            errors.append(f'{name}: expected non-identity BIGINT primary key {key}')
        mapping = rf'@TableId\(value = "{key}", type = IdType\.ASSIGN_ID\)\s+(?:@[^\n]+\s+)*private Long {field};'
        if not re.search(mapping, source):
            errors.append(f'{path.name}: expected ASSIGN_ID mapping from {key} to {field}')
        platform = name in PLATFORM_TABLES
        parent = 'BaseDO' if platform else 'TenantBaseDO'
        if not re.search(rf'extends\s+{parent}\b', source) or ('@TenantIgnore' in source) != platform:
            errors.append(f'{name}: inconsistent entity superclass or tenant exemption')
        column = re.search(r'^\s*`tenant_id`\s+bigint(?:\(\d+\))?\s+NOT NULL\b', tables[name], re.M | re.I)
        if (platform and name != 'system_tenant' and '`tenant_id`' in tables[name]) or (not platform and not column):
            errors.append(f'{name}: invalid tenant column for table ownership')
    for name in (set(tables) | PLATFORM_TABLES) - mapped:
        errors.append(f'{name}: missing entity mapping')


def check_dict_codes(backend_codes, errors):
    """核对管理端汇总的标准类型与已声明枚举，动态字典不进入常量表。

    @since 1.0.0
    """
    folder = ROOT / 'apps/web/ruoyi-ui-admin/src/dict'
    index = (folder / 'index.ts').read_text()
    frontend_codes = set()
    for path in sorted(folder.glob('*.ts')):
        if path.name == 'index.ts':
            continue
        source = path.read_text()
        for name, body in re.findall(r'export\s+const\s+(\w+_DICT)\s*=\s*\{([^}]*)}', source):
            if not re.search(r'\.\.\.' + re.escape(name) + r'\b', index):
                errors.append(f'{path.name}: {name} missing from DICT_TYPE')
            for key, code in re.findall(r"""^\s*(\w+)\s*:\s*['"]([^'"]+)['"]""", body, re.MULTILINE):
                if code in frontend_codes or key != code.upper():
                    errors.append(f'{path.name}: duplicate or mismatched dictionary entry {key} = {code}')
                frontend_codes.add(code)
    for code in sorted(backend_codes - frontend_codes):
        errors.append(f'{code}: missing from admin DICT_TYPE')
    for code in sorted(frontend_codes - backend_codes):
        errors.append(f'{code}: missing backend @DictEnum')


def check():
    """汇总源码中违反工程边界的声明。符合规范时返回 0，存在违规时返回 1。

    @since 1.0.0
    """
    errors = []
    check_tenant_tables(errors)
    dict_codes = set()
    count = 0
    for path in sorted(BACKEND.rglob('*.java')):
        relative = path.relative_to(BACKEND)
        if 'target' in relative.parts or 'src' not in relative.parts or 'java' not in relative.parts:
            continue
        source = path.read_text()
        match = PACKAGE.search(source)
        if not match:
            errors.append(f'{relative}: missing package declaration')
            continue
        count += 1
        package = match[1]
        java_index = relative.parts.index('java')
        folder_package = '.'.join(relative.parts[java_index + 1:-1])
        if package != folder_package:
            errors.append(f'{relative}: package does not match source directory')
        if package.startswith(('com.ruoyi.module.', 'com.ruoyi.framework.common')):
            errors.append(f'{relative}: legacy package root')
        if re.search(r'\.vo\.(admin|app|web)(\.|$)', package):
            errors.append(f'{relative}: only controllers are divided by channel; flatten model.vo')
        channel = re.search(r'\.controller\.(admin|app|web)(\.|$)', package)
        if channel and path.stem.endswith('Controller') and not path.stem.startswith(channel[1].capitalize()):
            errors.append(f'{relative}: controller class name must identify its channel')
        if 'main' not in relative.parts:
            continue
        for declaration in re.findall(r'^\s*@DictEnum\s*\((.*?)\)\s*(?=@|public|enum)', source, re.MULTILINE | re.DOTALL):
            type_match = re.search(r'\btype\s*=\s*"([^"]+)"', declaration)
            if not type_match:
                errors.append(f'{relative}: expected a literal @DictEnum type')
                continue
            code = type_match[1]
            if code in dict_codes:
                errors.append(f'{relative}: duplicate @DictEnum type {code}')
            dict_codes.add(code)
        namespace = 'framework' if relative.parts[0] == 'ruoyi-framework' else MODULES.get(relative.parts[0])
        if package == 'org.springframework.messaging.handler.invocation' and path.name == 'InvocableHandlerMethod.java':
            # 兼容上游 Spring 的覆盖类必须保留框架原有包名。
            namespace = None
        if namespace and not (package == f'com.ruoyi.{namespace}' or package.startswith(f'com.ruoyi.{namespace}.')):
            errors.append(f'{relative}: source belongs to the wrong module namespace')
        imports = IMPORT.findall(source)
        for imported in imports:
            target = imported.split('.')[2]
            if namespace == 'common' and target != 'common':
                errors.append(f'{relative}: common depends on {imported}')
            if namespace == 'framework' and target not in {'common', 'framework'}:
                errors.append(f'{relative}: framework depends on feature implementation {imported}')
            if '.service' in package and '.controller.' in imported:
                errors.append(f'{relative}: service imports controller-owned type {imported}')
            if namespace in FEATURE_MODULES and target in FEATURE_MODULES and namespace != target:
                if '.api.' not in imported:
                    errors.append(f'{relative}: cross-module access bypasses feature API: {imported}')
            if '.api' in package and target == namespace:
                if any(part in imported.split('.') for part in ['service', 'mapper', 'controller']):
                    errors.append(f'{relative}: API depends on implementation {imported}')
        if '.api' in package and path.stem.endswith('Impl'):
            errors.append(f'{relative}: API implementation belongs inside the owning feature')
    check_dict_codes(dict_codes, errors)
    if errors:
        print(f'Architecture check failed: {len(errors)} violations in {count} Java files.')
        for error in errors[:30]:
            print(' -', error)
        if len(errors) > 30:
            print(f' ... {len(errors) - 30} additional violations')
        return 1
    print(f'Architecture check passed: {count} Java files, {len(dict_codes)} standard dictionaries; package paths, dependency boundaries and Snowflake primary key and tenant mappings are consistent.')
    return 0


if __name__ == '__main__':
    sys.exit(check())
