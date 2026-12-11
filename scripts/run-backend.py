#!/usr/bin/env python3
"""Launch the packaged backend with ignored local environment settings."""
from pathlib import Path
import os
import subprocess

root = Path(__file__).resolve().parents[1]
environment = os.environ.copy()
for line in (root / '.env').read_text().splitlines():
    if line and not line.startswith('#'):
        key, value = line.split('=', 1)
        environment.setdefault(key, value)
jar = root / 'backend/ruoyi-server/target/ruoyi-server.jar'
if not jar.is_file():
    raise SystemExit('Build first: cd backend && mvn verify')
java = str(Path(environment['JAVA_HOME']) / 'bin/java') if environment.get('JAVA_HOME') else 'java'
raise SystemExit(subprocess.call([java, '-jar', str(jar)], cwd=root, env=environment))
