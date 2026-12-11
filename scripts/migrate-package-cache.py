#!/usr/bin/env python3
"""Migrate Java type names in this project's single Redis instance without deleting keys or TTLs.

Defaults to a dry run. Stop the old backend and back up Redis before --apply.
Only JSON string/hash cache entries are updated; identifiers and counters stay unchanged.
"""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import socket

ROOT = Path(__file__).resolve().parents[1]


class Redis:
    def __init__(self, host, port, password, database):
        self.socket = socket.create_connection((host, port), timeout=15)
        self.stream = self.socket.makefile('rwb')
        if password:
            self.command('AUTH', password)
        self.command('SELECT', database)

    def command(self, *args):
        args = [a if isinstance(a, bytes) else str(a).encode() for a in args]
        self.stream.write(b'*%d\r\n' % len(args) + b''.join(
            b'$%d\r\n' % len(a) + a + b'\r\n' for a in args))
        self.stream.flush()
        return self.read()

    def read(self):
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
        self.stream.close()
        self.socket.close()


def migrate(redis, mapping, apply=False):
    names = {key.encode(): value.encode() for key, value in mapping.items()}
    # Jackson writes both @class attributes and array-style type metadata. Also retain nested-class suffixes.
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
                # Never rewrite arbitrary binary data containing a coincidental name.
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
    mapping = json.loads((ROOT / 'docs/architecture/package-class-map.json').read_text())
    redis = Redis(environment.get('REDIS_HOST', '127.0.0.1'), int(environment.get('REDIS_PORT', '16389')),
                  environment.get('REDIS_PASSWORD', ''), int(environment.get('REDIS_DATABASE', '0')))
    try:
        print(json.dumps(migrate(redis, mapping, args.apply)))
    finally:
        redis.close()


if __name__ == '__main__':
    main()
