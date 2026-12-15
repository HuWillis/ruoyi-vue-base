package com.ruoyi.framework.elasticsearch.config;

import org.dromara.easyes.spring.annotation.EsMapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * Elasticsearch 配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EsMapperScan("${ruoyi.info.base-package}.**.mapper.es") // Easy-ES 会加载扫描范围内的类，避免扫描整个基础包
public class RuoyiElasticsearchAutoConfiguration {
}
