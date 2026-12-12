/**
 * Redis 监控概览，包含服务状态、键数量和命令统计。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface RedisMonitorInfoVO {
  /**
   * Redis服务端返回的运行指标。
   *
   * @since 1.0.0
   */
  info: RedisInfoVO
  /**
   * 当前逻辑库的键数量。
   *
   * @since 1.0.0
   */
  dbSize: number
  /**
   * 各命令的调用次数和耗时统计。
   *
   * @since 1.0.0
   */
  commandStats: RedisCommandStatsVO[]
}

/**
 * Redis 实例的内存、持久化、连接和复制指标。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface RedisInfoVO {
  /**
   * 由I/O线程处理的读取次数。
   *
   * @since 1.0.0
   */
  io_threaded_reads_processed: string
  /**
   * 开启客户端缓存跟踪的连接数。
   *
   * @since 1.0.0
   */
  tracking_clients: string
  /**
   * 服务启动后的运行秒数。
   *
   * @since 1.0.0
   */
  uptime_in_seconds: string
  /**
   * 集群通信使用的连接数。
   *
   * @since 1.0.0
   */
  cluster_connections: string
  /**
   * 当前子进程写时复制使用的内存字节数。
   *
   * @since 1.0.0
   */
  current_cow_size: string
  /**
   * 带容量单位的内存上限。
   *
   * @since 1.0.0
   */
  maxmemory_human: string
  /**
   * 上次AOF重写期间写时复制使用的字节数。
   *
   * @since 1.0.0
   */
  aof_last_cow_size: string
  /**
   * 上一个主节点的复制标识。
   *
   * @since 1.0.0
   */
  master_replid2: string
  /**
   * 复制积压缓冲区占用的字节数。
   *
   * @since 1.0.0
   */
  mem_replication_backlog: string
  /**
   * 是否已安排下一次AOF重写。
   *
   * @since 1.0.0
   */
  aof_rewrite_scheduled: string
  /**
   * 累计接收的网络字节数。
   *
   * @since 1.0.0
   */
  total_net_input_bytes: string
  /**
   * 进程常驻内存与分配器驻留内存之比。
   *
   * @since 1.0.0
   */
  rss_overhead_ratio: string
  /**
   * 当前后台周期任务的执行频率。
   *
   * @since 1.0.0
   */
  hz: string
  /**
   * 距上次写时复制内存采样的秒数。
   *
   * @since 1.0.0
   */
  current_cow_size_age: string
  /**
   * Redis服务端构建标识。
   *
   * @since 1.0.0
   */
  redis_build_id: string
  /**
   * 消费者组已存在的错误统计。
   *
   * @since 1.0.0
   */
  errorstat_BUSYGROUP: string
  /**
   * 上一次后台重写AOF的状态。
   *
   * @since 1.0.0
   */
  aof_last_bgrewrite_status: string
  /**
   * 网络事件使用的多路复用接口。
   *
   * @since 1.0.0
   */
  multiplexing_api: string
  /**
   * 近期客户端输出缓冲区的最大容量。
   *
   * @since 1.0.0
   */
  client_recent_max_output_buffer: string
  /**
   * 分配器驻留在物理内存中的字节数。
   *
   * @since 1.0.0
   */
  allocator_resident: string
  /**
   * 常驻内存与已分配内存之差，单位为字节。
   *
   * @since 1.0.0
   */
  mem_fragmentation_bytes: string
  /**
   * 当前AOF文件的字节数。
   *
   * @since 1.0.0
   */
  aof_current_size: string
  /**
   * 复制积压缓冲区首字节的复制偏移量。
   *
   * @since 1.0.0
   */
  repl_backlog_first_byte_offset: string
  /**
   * 客户端缓存跟踪的前缀总数。
   *
   * @since 1.0.0
   */
  tracking_total_prefixes: string
  /**
   * 服务运行模式。
   *
   * @since 1.0.0
   */
  redis_mode: string
  /**
   * 构建时源码工作区的改动标记。
   *
   * @since 1.0.0
   */
  redis_git_dirty: string
  /**
   * 延迟执行的AOF刷盘次数。
   *
   * @since 1.0.0
   */
  aof_delayed_fsync: string
  /**
   * 分配器驻留内存与活动内存之差，单位为字节。
   *
   * @since 1.0.0
   */
  allocator_rss_bytes: string
  /**
   * 复制积压缓冲区保留的历史字节数。
   *
   * @since 1.0.0
   */
  repl_backlog_histlen: string
  /**
   * 是否正在使用多线程I/O。
   *
   * @since 1.0.0
   */
  io_threads_active: string
  /**
   * 进程常驻内存超出分配器驻留内存的字节数。
   *
   * @since 1.0.0
   */
  rss_overhead_bytes: string
  /**
   * 主机物理内存总字节数。
   *
   * @since 1.0.0
   */
  total_system_memory: string
  /**
   * 是否正在从持久化文件加载数据。
   *
   * @since 1.0.0
   */
  loading: string
  /**
   * 因内存限制而被淘汰的键数量。
   *
   * @since 1.0.0
   */
  evicted_keys: string
  /**
   * 允许同时连接的客户端数量上限。
   *
   * @since 1.0.0
   */
  maxclients: string
  /**
   * 是否启用集群模式。
   *
   * @since 1.0.0
   */
  cluster_enabled: string
  /**
   * Redis服务端版本。
   *
   * @since 1.0.0
   */
  redis_version: string
  /**
   * 是否启用复制积压缓冲区。
   *
   * @since 1.0.0
   */
  repl_backlog_active: string
  /**
   * AOF缓冲区占用的字节数。
   *
   * @since 1.0.0
   */
  mem_aof_buffer: string
  /**
   * 分配器碎片占用的字节数。
   *
   * @since 1.0.0
   */
  allocator_frag_bytes: string
  /**
   * 由I/O线程处理的写入次数。
   *
   * @since 1.0.0
   */
  io_threaded_writes_processed: string
  /**
   * 每秒处理的命令数。
   *
   * @since 1.0.0
   */
  instantaneous_ops_per_sec: string
  /**
   * 带容量单位的已用内存。
   *
   * @since 1.0.0
   */
  used_memory_human: string
  /**
   * 累计返回的错误响应数。
   *
   * @since 1.0.0
   */
  total_error_replies: string
  /**
   * 当前实例在主从复制中的角色。
   *
   * @since 1.0.0
   */
  role: string
  /**
   * 配置的最大内存字节数。
   *
   * @since 1.0.0
   */
  maxmemory: string
  /**
   * Lua引擎占用的字节数。
   *
   * @since 1.0.0
   */
  used_memory_lua: string
  /**
   * 本次后台保存快照已用的秒数。
   *
   * @since 1.0.0
   */
  rdb_current_bgsave_time_sec: string
  /**
   * 启动服务所需的内存字节数。
   *
   * @since 1.0.0
   */
  used_memory_startup: string
  /**
   * 主线程在内核态消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_sys_main_thread: string
  /**
   * 仍在等待异步释放的对象数。
   *
   * @since 1.0.0
   */
  lazyfree_pending_objects: string
  /**
   * 等待后台刷盘的AOF任务数。
   *
   * @since 1.0.0
   */
  aof_pending_bio_fsync: string
  /**
   * 有效数据占扣除启动开销后内存的百分比。
   *
   * @since 1.0.0
   */
  used_memory_dataset_perc: string
  /**
   * 分配器活动内存与实际分配内存之比。
   *
   * @since 1.0.0
   */
  allocator_frag_ratio: string
  /**
   * 服务端架构的位数。
   *
   * @since 1.0.0
   */
  arch_bits: string
  /**
   * 主线程在用户态消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_user_main_thread: string
  /**
   * 普通客户端占用的内存字节数。
   *
   * @since 1.0.0
   */
  mem_clients_normal: string
  /**
   * 清理过期键达到时间限制的次数。
   *
   * @since 1.0.0
   */
  expired_time_cap_reached_count: string
  /**
   * 非预期错误响应数。
   *
   * @since 1.0.0
   */
  unexpected_error_replies: string
  /**
   * 进程常驻内存与已用内存之比。
   *
   * @since 1.0.0
   */
  mem_fragmentation_ratio: string
  /**
   * 上次重写AOF的耗时，单位为秒。
   *
   * @since 1.0.0
   */
  aof_last_rewrite_time_sec: string
  /**
   * 当前主节点的复制标识。
   *
   * @since 1.0.0
   */
  master_replid: string
  /**
   * 是否正在后台重写AOF。
   *
   * @since 1.0.0
   */
  aof_rewrite_in_progress: string
  /**
   * 用于计算键空闲时长的逻辑时钟。
   *
   * @since 1.0.0
   */
  lru_clock: string
  /**
   * 内存达到上限时使用的键淘汰策略。
   *
   * @since 1.0.0
   */
  maxmemory_policy: string
  /**
   * 当前服务进程的运行标识。
   *
   * @since 1.0.0
   */
  run_id: string
  /**
   * 最近一次创建子进程的耗时，单位为微秒。
   *
   * @since 1.0.0
   */
  latest_fork_usec: string
  /**
   * 客户端缓存跟踪的关联项数量。
   *
   * @since 1.0.0
   */
  tracking_total_items: string
  /**
   * 服务启动后累计处理的命令数。
   *
   * @since 1.0.0
   */
  total_commands_processed: string
  /**
   * 因到期而删除的键数量。
   *
   * @since 1.0.0
   */
  expired_keys: string
  /**
   * 通用命令错误统计。
   *
   * @since 1.0.0
   */
  errorstat_ERR: string
  /**
   * 已分配的内存字节数。
   *
   * @since 1.0.0
   */
  used_memory: string
  /**
   * 模块创建的子进程是否正在运行。
   *
   * @since 1.0.0
   */
  module_fork_in_progress: string
  /**
   * 认证失败的错误统计。
   *
   * @since 1.0.0
   */
  errorstat_WRONGPASS: string
  /**
   * 待写入AOF的缓冲区字节数。
   *
   * @since 1.0.0
   */
  aof_buffer_length: string
  /**
   * 执行序列化载荷检查的次数。
   *
   * @since 1.0.0
   */
  dump_payload_sanitizations: string
  /**
   * 从节点连接占用的内存字节数。
   *
   * @since 1.0.0
   */
  mem_clients_slaves: string
  /**
   * 查询未命中的次数。
   *
   * @since 1.0.0
   */
  keyspace_misses: string
  /**
   * 服务端当前的Unix时间戳，单位为微秒。
   *
   * @since 1.0.0
   */
  server_time_usec: string
  /**
   * 服务进程的可执行文件路径。
   *
   * @since 1.0.0
   */
  executable: string
  /**
   * 累计异步释放的对象数。
   *
   * @since 1.0.0
   */
  lazyfreed_objects: string
  /**
   * 默认逻辑库的键数量及过期统计。
   *
   * @since 1.0.0
   */
  db0: string
  /**
   * 带容量单位的历史内存使用峰值。
   *
   * @since 1.0.0
   */
  used_memory_peak_human: string
  /**
   * 查询命中次数。
   *
   * @since 1.0.0
   */
  keyspace_hits: string
  /**
   * 上次保存快照时写时复制占用的内存字节数。
   *
   * @since 1.0.0
   */
  rdb_last_cow_size: string
  /**
   * 是否有待执行的AOF重写请求。
   *
   * @since 1.0.0
   */
  aof_pending_rewrite: string
  /**
   * 管理数据结构等开销使用的字节数。
   *
   * @since 1.0.0
   */
  used_memory_overhead: string
  /**
   * 主动整理时已迁移的内存分配块数量。
   *
   * @since 1.0.0
   */
  active_defrag_hits: string
  /**
   * 服务端TCP监听端口。
   *
   * @since 1.0.0
   */
  tcp_port: string
  /**
   * 服务已运行的天数。
   *
   * @since 1.0.0
   */
  uptime_in_days: string
  /**
   * 当前内存占历史峰值的百分比。
   *
   * @since 1.0.0
   */
  used_memory_peak_perc: string
  /**
   * 本次保存过程中已处理的键数量。
   *
   * @since 1.0.0
   */
  current_save_keys_processed: string
  /**
   * 正在等待阻塞命令返回的客户端数量。
   *
   * @since 1.0.0
   */
  blocked_clients: string
  /**
   * 累计处理的读取次数。
   *
   * @since 1.0.0
   */
  total_reads_processed: string
  /**
   * 过期清理累计使用的CPU毫秒数。
   *
   * @since 1.0.0
   */
  expire_cycle_cpu_milliseconds: string
  /**
   * 部分重新同步失败的次数。
   *
   * @since 1.0.0
   */
  sync_partial_err: string
  /**
   * 带容量单位的脚本内存用量。
   *
   * @since 1.0.0
   */
  used_memory_scripts_human: string
  /**
   * 当前AOF重写已经持续的秒数。
   *
   * @since 1.0.0
   */
  aof_current_rewrite_time_sec: string
  /**
   * AOF启用。
   *
   * @since 1.0.0
   */
  aof_enabled: string
  /**
   * 服务进程的监管方式。
   *
   * @since 1.0.0
   */
  process_supervised: string
  /**
   * 主节点当前的复制偏移量。
   *
   * @since 1.0.0
   */
  master_repl_offset: string
  /**
   * 有效数据占用的内存字节数。
   *
   * @since 1.0.0
   */
  used_memory_dataset: string
  /**
   * 进程在用户态累计消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_user: string
  /**
   * 上一次后台保存快照的结果。
   *
   * @since 1.0.0
   */
  rdb_last_bgsave_status: string
  /**
   * 客户端缓存跟踪的键数量。
   *
   * @since 1.0.0
   */
  tracking_total_keys: string
  /**
   * 服务使用的原子变量实现。
   *
   * @since 1.0.0
   */
  atomicvar_api: string
  /**
   * 分配器驻留内存与活动内存之比。
   *
   * @since 1.0.0
   */
  allocator_rss_ratio: string
  /**
   * 近期客户端输入缓冲区的最大容量。
   *
   * @since 1.0.0
   */
  client_recent_max_input_buffer: string
  /**
   * 客户端数in超时表格。
   *
   * @since 1.0.0
   */
  clients_in_timeout_table: string
  /**
   * 最近一次追加写入AOF的结果。
   *
   * @since 1.0.0
   */
  aof_last_write_status: string
  /**
   * 服务使用的内存分配器。
   *
   * @since 1.0.0
   */
  mem_allocator: string
  /**
   * 脚本缓存占用的内存字节数。
   *
   * @since 1.0.0
   */
  used_memory_scripts: string
  /**
   * 历史内存使用峰值，单位为字节。
   *
   * @since 1.0.0
   */
  used_memory_peak: string
  /**
   * 流程编号。
   *
   * @since 1.0.0
   */
  process_id: string
  /**
   * 主节点故障转移状态。
   *
   * @since 1.0.0
   */
  master_failover_state: string
  /**
   * 未认证访问的错误统计。
   *
   * @since 1.0.0
   */
  errorstat_NOAUTH: string
  /**
   * 进程在内核态消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_sys: string
  /**
   * 复制积压缓冲区容量，单位为字节。
   *
   * @since 1.0.0
   */
  repl_backlog_size: string
  /**
   * 已连接的从节点数量。
   *
   * @since 1.0.0
   */
  connected_slaves: string
  /**
   * 当前保存键数量总计。
   *
   * @since 1.0.0
   */
  current_save_keys_total: string
  /**
   * gcc版本。
   *
   * @since 1.0.0
   */
  gcc_version: string
  /**
   * 带容量单位的系统物理内存。
   *
   * @since 1.0.0
   */
  total_system_memory_human: string
  /**
   * 全量同步次数。
   *
   * @since 1.0.0
   */
  sync_full: string
  /**
   * 已连接的普通客户端数量。
   *
   * @since 1.0.0
   */
  connected_clients: string
  /**
   * 模块上次创建子进程时的写时复制内存字节数。
   *
   * @since 1.0.0
   */
  module_fork_last_cow_size: string
  /**
   * 累计处理的写入次数。
   *
   * @since 1.0.0
   */
  total_writes_processed: string
  /**
   * 分配器活动内存字节数。
   *
   * @since 1.0.0
   */
  allocator_active: string
  /**
   * 累计发出的网络字节数。
   *
   * @since 1.0.0
   */
  total_net_output_bytes: string
  /**
   * 存在订阅者的频道数量。
   *
   * @since 1.0.0
   */
  pubsub_channels: string
  /**
   * 当前子进程任务进度百分比。
   *
   * @since 1.0.0
   */
  current_fork_perc: string
  /**
   * 主动整理中有内存迁移的键数量。
   *
   * @since 1.0.0
   */
  active_defrag_key_hits: string
  /**
   * 最近一次保存快照后发生的数据变更数。
   *
   * @since 1.0.0
   */
  rdb_changes_since_last_save: string
  /**
   * 当前每秒接收的网络数据量，单位为KB。
   *
   * @since 1.0.0
   */
  instantaneous_input_kbps: string
  /**
   * 带容量单位的进程常驻内存。
   *
   * @since 1.0.0
   */
  used_memory_rss_human: string
  /**
   * 配置的后台周期任务执行频率。
   *
   * @since 1.0.0
   */
  configured_hz: string
  /**
   * 抽样估算的过期键占比。
   *
   * @since 1.0.0
   */
  expired_stale_perc: string
  /**
   * 主动整理时未迁移的内存分配块数量。
   *
   * @since 1.0.0
   */
  active_defrag_misses: string
  /**
   * 子进程在内核态累计消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_sys_children: string
  /**
   * 当前缓存的脚本数。
   *
   * @since 1.0.0
   */
  number_of_cached_scripts: string
  /**
   * 部分重新同步成功的次数。
   *
   * @since 1.0.0
   */
  sync_partial_ok: string
  /**
   * 带容量单位的Lua内存用量。
   *
   * @since 1.0.0
   */
  used_memory_lua_human: string
  /**
   * 上次成功保存快照的Unix时间戳，单位为秒。
   *
   * @since 1.0.0
   */
  rdb_last_save_time: string
  /**
   * 已订阅的频道匹配模式数量。
   *
   * @since 1.0.0
   */
  pubsub_patterns: string
  /**
   * 从节点跟踪过期时间的键数量。
   *
   * @since 1.0.0
   */
  slave_expires_tracked_keys: string
  /**
   * 构建使用的源码提交标识。
   *
   * @since 1.0.0
   */
  redis_git_sha1: string
  /**
   * 进程常驻内存字节数。
   *
   * @since 1.0.0
   */
  used_memory_rss: string
  /**
   * 最近一次后台保存快照用时，单位为秒。
   *
   * @since 1.0.0
   */
  rdb_last_bgsave_time_sec: string
  /**
   * 宿主操作系统信息。
   *
   * @since 1.0.0
   */
  os: string
  /**
   * 计算内存淘汰时排除的内存字节数。
   *
   * @since 1.0.0
   */
  mem_not_counted_for_evict: string
  /**
   * 是否正在主动整理内存碎片。
   *
   * @since 1.0.0
   */
  active_defrag_running: string
  /**
   * 因达到客户端数量上限被拒绝的连接数。
   *
   * @since 1.0.0
   */
  rejected_connections: string
  /**
   * AOF重写缓冲区字节数。
   *
   * @since 1.0.0
   */
  aof_rewrite_buffer_length: string
  /**
   * 累计创建子进程次数。
   *
   * @since 1.0.0
   */
  total_forks: string
  /**
   * 主动整理中无需内存迁移的键数量。
   *
   * @since 1.0.0
   */
  active_defrag_key_misses: string
  /**
   * 分配器实际分配的内存字节数。
   *
   * @since 1.0.0
   */
  allocator_allocated: string
  /**
   * 启动或上次重写后的AOF基准字节数。
   *
   * @since 1.0.0
   */
  aof_base_size: string
  /**
   * 当前每秒发送的网络数据量，单位为KB。
   *
   * @since 1.0.0
   */
  instantaneous_output_kbps: string
  /**
   * 上一复制标识仍然有效的偏移上限。
   *
   * @since 1.0.0
   */
  second_repl_offset: string
  /**
   * 是否正在后台保存RDB快照。
   *
   * @since 1.0.0
   */
  rdb_bgsave_in_progress: string
  /**
   * 子进程在用户态累计消耗的CPU秒数。
   *
   * @since 1.0.0
   */
  used_cpu_user_children: string
  /**
   * 服务启动后累计接受的连接数。
   *
   * @since 1.0.0
   */
  total_connections_received: string
  /**
   * 为迁移命令缓存的连接数。
   *
   * @since 1.0.0
   */
  migrate_cached_sockets: string
}

/**
 * 单个 Redis 命令的调用次数与累计耗时。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface RedisCommandStatsVO {
  /**
   * 命令名称。
   *
   * @since 1.0.0
   */
  command: string
  /**
   * 命令调用次数。
   *
   * @since 1.0.0
   */
  calls: number
  /**
   * 命令执行累计耗时，单位为微秒。
   *
   * @since 1.0.0
   */
  usec: number
}
