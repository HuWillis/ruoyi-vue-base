#!/usr/bin/env python3
"""迁移单个 Redis 实例中 JSON 缓存的 Java 类型标识，保留原有键和有效期。

默认只读预览。使用 --apply 前先停止旧后端并备份 Redis。仅转换字符串和哈希中的
JSON 类型元数据，不修改编号与计数器。

@author HuWillis
@since 1.0.0
"""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import socket

ROOT = Path(__file__).resolve().parents[3]


class Redis:
    """通过单个连接读写 Redis 命令和响应，调用结束后需关闭连接。

    @author HuWillis
    @since 1.0.0
    """
    def __init__(self, host, port, password, database):
        """连接指定主机和端口，按需认证并选择目标逻辑库。

        @since 1.0.0
        """
        self.socket = socket.create_connection((host, port), timeout=15)
        self.stream = self.socket.makefile('rwb')
        if password:
            self.command('AUTH', password)
        self.command('SELECT', database)

    def command(self, *args):
        """按 RESP 协议发送一条命令，并返回对应的解码结果。

        @since 1.0.0
        """
        args = [a if isinstance(a, bytes) else str(a).encode() for a in args]
        self.stream.write(b'*%d\r\n' % len(args) + b''.join(
            b'$%d\r\n' % len(a) + a + b'\r\n' for a in args))
        self.stream.flush()
        return self.read()

    def read(self):
        """按响应类型读取字符串、整数或数组，遇到 Redis 错误响应时抛出异常。

        @since 1.0.0
        """
        line = self.stream.readline()
        if not line.endswith(b'\r\n'):
            raise RuntimeError('Redis connection ended unexpectedly')
        kind, value = line[:1], line[1:-2]
        if kind == b'-':
            raise RuntimeError('Redis rejected a migration command')
        if kind == b'+':
            return value
        if kind == b':':
            return int(value)
        if kind == b'$':
            size = int(value)
            if size == -1:
                return None
            data = self.stream.read(size)
            if len(data) != size or self.stream.read(2) != b'\r\n':
                raise RuntimeError('Incomplete Redis response')
            return data
        if kind == b'*':
            return [self.read() for _ in range(int(value))]
        raise RuntimeError('Unsupported Redis response')

    def close(self):
        """关闭读写流及底层网络连接。

        @since 1.0.0
        """
        self.stream.close()
        self.socket.close()


def migrate(redis, mapping, apply=False):
    """按 mapping 替换缓存中的类型标识，返回各类键及命中数量。只有 apply 为真才写回。

    @since 1.0.0
    """
    names = {key.encode(): value.encode() for key, value in mapping.items()}
    # 同时处理 Jackson 的 @class 属性和数组类型标记，保留内部类后缀。
    pattern = re.compile(rb'(?<=")(' + b'|'.join(re.escape(k) for k in sorted(names, key=len, reverse=True))
                         + rb')(?=["$])')
    types, examined, changed = Counter(), 0, 0
    cursor = b'0'
    seen = set()
    while True:
        cursor, keys = redis.command('SCAN', cursor, 'COUNT', 200)
        for key in keys:
            if key in seen:
                continue
            seen.add(key)
            kind = redis.command('TYPE', key)
            types[kind.decode()] += 1
            if kind == b'string':
                entries = [(None, redis.command('GET', key))]
            elif kind == b'hash':
                values = redis.command('HGETALL', key)
                entries = list(zip(values[::2], values[1::2]))
            else:
                continue
            for field, old in entries:
                if old is None:
                    continue
                examined += 1
                new = pattern.sub(lambda match: names[match[0]], old)
                if old == new:
                    continue
                # 二进制内容即使碰巧包含相同名称也不能替换。
                json.loads(old)
                json.loads(new)
                if apply:
                    if field is None:
                        script = "if redis.call('GET',KEYS[1])~=ARGV[1] then return 0 end " \
                                 "redis.call('SET',KEYS[1],ARGV[2],'KEEPTTL') return 1"
                        updated = redis.command('EVAL', script, 1, key, old, new)
                    else:
                        script = "if redis.call('HGET',KEYS[1],ARGV[1])~=ARGV[2] then return 0 end " \
                                 "redis.call('HSET',KEYS[1],ARGV[1],ARGV[3]) return 1"
                        updated = redis.command('EVAL', script, 1, key, field, old, new)
                    if updated != 1:
                        raise RuntimeError('Cache changed concurrently; stop all backend instances and rerun')
                changed += 1
        if cursor == b'0':
            break
    return {'mode': 'apply' if apply else 'dry-run', 'key_types': dict(types),
            'entries_examined': examined, 'entries_changed': changed}


def main():
    """读取类型迁移映射，根据命令行选项预览或执行迁移并汇总结果。

    @since 1.0.0
    """
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()
    environment = {}
    if (ROOT / '.env').exists():
        for line in (ROOT / '.env').read_text().splitlines():
            if line and not line.startswith('#'):
                key, value = line.split('=', 1)
                environment[key] = value
    environment.update(os.environ)
    mapping = json.loads((ROOT / 'delivery/ruoyi-docs/architecture/package-class-map.json').read_text())
    redis = Redis(environment.get('REDIS_HOST', '127.0.0.1'), int(environment.get('REDIS_PORT', '16389')),
                  environment.get('REDIS_PASSWORD', ''), int(environment.get('REDIS_DATABASE', '0')))
    try:
        print(json.dumps(migrate(redis, mapping, args.apply)))
    finally:
        redis.close()


if __name__ == '__main__':
    main()
