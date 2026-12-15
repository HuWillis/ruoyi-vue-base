#!/usr/bin/env python3
"""首次生成本地凭据、SQL 和开发配置，已有初始化时拒绝覆盖。

--docker 供一次性初始化容器使用，启用前后端容器并准备可挂载的 SQL。
--add-datasource-key 仅向旧版 .env 追加缺失的加密密钥，禁止用于已有加密记录的环境。

@author HuWillis
@since 1.0.0
"""
from pathlib import Path
import argparse
import os
import secrets
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[3]

def main():
    """在尚未初始化的工作目录中生成本地凭据，并据此渲染初始化脚本。

    @since 1.0.0
    """
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--docker', action='store_true', help='启用本地四容器部署')
    parser.add_argument('--add-datasource-key', action='store_true', help='仅补充旧版 .env 缺失的数据源密钥')
    args = parser.parse_args()
    if args.add_datasource_key:
        env = ROOT / '.env'
        if not env.is_file() or args.docker:
            parser.error('Use --add-datasource-key alone in an existing local installation.')
        with env.open('r+', encoding='utf-8') as file:
            content = file.read()
            if 'MYBATIS_PLUS_ENCRYPTOR_PASSWORD' in content:
                raise SystemExit('Existing datasource key setting found; refusing to overwrite it.')
            file.seek(0, os.SEEK_END)
            if not content.endswith('\n'):
                file.write('\n')
            file.write('MYBATIS_PLUS_ENCRYPTOR_PASSWORD=' + secrets.token_hex(16) + '\n')
        print('Added a local datasource key. Keep the .env file with your database backups.')
        return
    init = ROOT / '.local/mysql-init'
    if (ROOT / '.env').exists() or init.exists():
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
        'MYBATIS_PLUS_ENCRYPTOR_PASSWORD': secrets.token_hex(16),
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
    init.mkdir(parents=True, mode=0o700)
    if args.docker:
        # 宿主机保留私有父目录。只挂载子目录，供容器内不同 UID 的 mysql 账号读取。
        init = init / 'sql'
        init.mkdir()
        init.chmod(0o755)
        credentials.update({
            'COMPOSE_PROFILES': 'app',
            'MYSQL_IMAGE': 'mysql:8.0.44',
            'REDIS_IMAGE': 'redis:7.4.7-alpine',
            'MYSQL_INIT_DIR': './' + init.relative_to(ROOT).as_posix(),
        })
    for source in sorted((ROOT / 'platform/ruoyi-database/mysql').glob('*.sql')):
        shutil.copyfile(source, init / source.name)
    seed = (ROOT / 'platform/ruoyi-database/mysql/03-seed.sql.in').read_text(encoding='utf-8')
    seed = seed.replace('__ADMIN_BCRYPT__', password_hash).replace('__OAUTH_SECRET__', credentials['OAUTH_SECRET'])
    (init / '03-seed.sql').write_text(seed, encoding='utf-8')
    if args.docker:
        for sql in init.glob('*.sql'):
            sql.chmod(0o644)
    else:
        (init / '03-seed.sql').chmod(0o600)
    fd = os.open(ROOT / '.env', os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, 'w') as file:
        file.write('# Local development only. Do not commit this file.\n')
        file.write('\n'.join(f'{key}={value}' for key, value in credentials.items()) + '\n')
    frontend_override = ROOT / 'apps/web/ruoyi-ui-admin/.env.development.local'
    if not frontend_override.exists():
        frontend_override.write_text('VITE_APP_CAPTCHA_ENABLE=false\n')
    print('Local credentials and initialization SQL prepared. Credentials are in the ignored .env file.')

if __name__ == '__main__':
    main()
