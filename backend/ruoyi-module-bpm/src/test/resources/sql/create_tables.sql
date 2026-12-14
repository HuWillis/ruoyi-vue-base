CREATE TABLE IF NOT EXISTS "bpm_user_group" (
    "user_group_id" bigint NOT NULL,
    "name" varchar(63) NOT NULL,
    "description" varchar(255) NOT NULL,
    "status" tinyint NOT NULL,
    "user_ids" varchar(255) NOT NULL,
    "creator" varchar(64) DEFAULT '',
    "create_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updater" varchar(64) DEFAULT '',
    "update_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "deleted" bit NOT NULL DEFAULT FALSE,
    "tenant_id" bigint not null default 0,
    PRIMARY KEY ("user_group_id")
) COMMENT '用户组';

CREATE TABLE IF NOT EXISTS "bpm_category" (
    "category_id" bigint NOT NULL,
    "name" varchar(63) NOT NULL,
    "code" varchar(63) NOT NULL,
    "description" varchar(255) NOT NULL,
    "status" tinyint NOT NULL,
    "sort" int NOT NULL,
    "creator" varchar(64) DEFAULT '',
    "create_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updater" varchar(64) DEFAULT '',
    "update_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "deleted" bit NOT NULL DEFAULT FALSE,
    "tenant_id" bigint not null default 0,
    PRIMARY KEY ("category_id")
) COMMENT '分类';

CREATE TABLE IF NOT EXISTS "bpm_form" (
    "form_id" bigint NOT NULL,
    "name" varchar(63) NOT NULL,
    "status" tinyint NOT NULL,
    "fields" varchar(255) NOT NULL,
    "conf" varchar(255) NOT NULL,
    "remark" varchar(255),
    "creator" varchar(64) DEFAULT '',
    "create_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updater" varchar(64) DEFAULT '',
    "update_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "deleted" bit NOT NULL DEFAULT FALSE,
    "tenant_id" bigint not null default 0,
    PRIMARY KEY ("form_id")
) COMMENT '动态表单';

CREATE TABLE IF NOT EXISTS "bpm_process_expression" (
    "process_expression_id" bigint NOT NULL,
    "name" varchar(63) NOT NULL,
    "status" tinyint NOT NULL,
    "expression" varchar(255) NOT NULL,
    "creator" varchar(64) DEFAULT '',
    "create_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updater" varchar(64) DEFAULT '',
    "update_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "deleted" bit NOT NULL DEFAULT FALSE,
    "tenant_id" bigint not null default 0,
    PRIMARY KEY ("process_expression_id")
) COMMENT '流程表达式';

CREATE TABLE IF NOT EXISTS "bpm_process_listener" (
    "process_listener_id" bigint NOT NULL,
    "name" varchar(63) NOT NULL,
    "status" tinyint NOT NULL,
    "type" varchar(30) NOT NULL,
    "event" varchar(30) NOT NULL,
    "value_type" varchar(30) NOT NULL,
    "value" varchar(255) NOT NULL,
    "creator" varchar(64) DEFAULT '',
    "create_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updater" varchar(64) DEFAULT '',
    "update_time" timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "deleted" bit NOT NULL DEFAULT FALSE,
    "tenant_id" bigint not null default 0,
    PRIMARY KEY ("process_listener_id")
) COMMENT '流程监听器';


