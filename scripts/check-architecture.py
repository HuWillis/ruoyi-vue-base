#!/usr/bin/env python3
"""Check the package boundaries approved for this modular monolith; no third-party tools required."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = re.compile(r'^package\s+([\w.]+)\s*;', re.MULTILINE)
IMPORT = re.compile(r'^import\s+(?:static\s+)?(com\.ruoyi\.[\w.*]+)\s*;', re.MULTILINE)
MODULES = {'ruoyi-common': 'common', 'ruoyi-module-system': 'system',
           'ruoyi-module-infra': 'infra', 'ruoyi-module-bpm': 'workflow', 'ruoyi-server': 'server'}
FEATURE_MODULES = {'system', 'infra', 'workflow'}


def check():
    errors = []
    count = 0
    for path in sorted((ROOT / 'backend').rglob('*.java')):
        relative = path.relative_to(ROOT)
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
        namespace = 'framework' if relative.parts[1] == 'ruoyi-framework' else MODULES.get(relative.parts[1])
        if package == 'org.springframework.messaging.handler.invocation' and path.name == 'InvocableHandlerMethod.java':
            # Existing upstream Spring compatibility override must keep its external package.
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
    if errors:
        print(f'Architecture check failed: {len(errors)} violations in {count} Java files.')
        for error in errors[:30]:
            print(' -', error)
        if len(errors) > 30:
            print(f' ... {len(errors) - 30} additional violations')
        return 1
    print(f'Architecture check passed: {count} Java files; package paths and dependency boundaries are consistent.')
    return 0


if __name__ == '__main__':
    sys.exit(check())
