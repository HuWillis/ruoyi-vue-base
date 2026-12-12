#!/usr/bin/env python3
"""初始化本地环境文件和首次安装所需的 SQL，避免在终端显示凭据。

@author HuWillis
@since 1.0.0
"""
from pathlib import Path
import os
import secrets
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[1]

def main():
    """在尚未初始化的工作目录中生成本地凭据，并据此渲染初始化脚本。

    @since 1.0.0
    """
    if (ROOT / '.env').exists() or (ROOT / '.local/mysql-init').exists():
        raise SystemExit('Local initialization already exists; refusing to overwrite credentials or SQL.')
    htpasswd = shutil.which('htpasswd')
    if not htpasswd:
        raise SystemExit('Install Apache htpasswd (apache2-utils on Debian/Ubuntu), then rerun.')
    credentials = {
        'DB_NAME': 'ruoyi_base',
        'DB_USERNAME': 'ruoyi',
        'DB_PASSWORD': secrets.token_urlsafe(32),
        'MYSQL_ROOT_PASSWORD': secrets.token_urlsafe(32),
        'REDIS_PASSWORD': secrets.token_urlsafe(32),
        'OAUTH_SECRET': secrets.token_urlsafe(32),
        'ADMIN_PASSWORD': secrets.token_urlsafe(12),
        'CAPTCHA_ENABLE': 'false',
        'REDIS_HOST': '127.0.0.1',
        'REDIS_PORT': '16389',
        'SERVER_PORT': '48080',
        'ADMIN_UI_URL': 'http://localhost:15173',
    }
    result = subprocess.run([htpasswd, '-niBC', '12', 'admin'],
                            input=credentials['ADMIN_PASSWORD'] + '\n', text=True,
                            capture_output=True, check=True)
    password_hash = result.stdout.strip().split(':', 1)[1]
    if not password_hash.startswith(('$2y$', '$2b$', '$2a$')):
        raise SystemExit('Unexpected password hash format.')
    init = ROOT / '.local/mysql-init'
    init.mkdir(parents=True, mode=0o700)
    for source in sorted((ROOT / 'database/mysql').glob('*.sql')):
        shutil.copyfile(source, init / source.name)
    seed = (ROOT / 'database/mysql/03-seed.sql.in').read_text()
    seed = seed.replace('__ADMIN_BCRYPT__', password_hash).replace('__OAUTH_SECRET__', credentials['OAUTH_SECRET'])
    (init / '03-seed.sql').write_text(seed)
    os.chmod(init / '03-seed.sql', 0o600)
    fd = os.open(ROOT / '.env', os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, 'w') as file:
        file.write('# Local development only. Do not commit this file.\n')
        file.write('\n'.join(f'{key}={value}' for key, value in credentials.items()) + '\n')
    frontend_override = ROOT / 'frontend/.env.development.local'
    if not frontend_override.exists():
        frontend_override.write_text('VITE_APP_CAPTCHA_ENABLE=false\n')
    print('Local credentials and initialization SQL prepared. Credentials are in the ignored .env file.')

if __name__ == '__main__':
    main()
