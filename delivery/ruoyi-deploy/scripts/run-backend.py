#!/usr/bin/env python3
"""读取本地环境参数，使用已有的后端 JAR 启动应用，外部环境变量优先。

@author HuWillis
@since 1.0.0
"""
from pathlib import Path
import os
import subprocess

root = Path(__file__).resolve().parents[3]
environment = os.environ.copy()
for line in (root / '.env').read_text().splitlines():
    if line and not line.startswith('#'):
        key, value = line.split('=', 1)
        environment.setdefault(key, value)
jar = root / 'platform/ruoyi-backend/ruoyi-server/target/ruoyi-server.jar'
if not jar.is_file():
    raise SystemExit('Build first: cd platform/ruoyi-backend && mvn verify')
java = str(Path(environment['JAVA_HOME']) / 'bin/java') if environment.get('JAVA_HOME') else 'java'
raise SystemExit(subprocess.call([java, '-jar', str(jar)], cwd=root, env=environment))
