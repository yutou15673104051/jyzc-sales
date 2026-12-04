package com.sbwork.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.Configuration;

/**
 * Mapper 扫描器
 * @author sbjw
 */
@Configuration
@MapperScan(
        basePackages = "com.sbwork.**.persistence",
        sqlSessionTemplateRef = "multipleSqlSessionTemplate"
)
@AutoConfigureAfter(DcConfig.class)
public class MyBatisMapperScannerConfig {
}
