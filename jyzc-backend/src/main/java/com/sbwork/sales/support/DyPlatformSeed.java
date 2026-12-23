package com.sbwork.sales.support;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 给监控池、评论和评论 curl 配置补上平台。旧数据回填为抖音。
 */
@Component
@Order(0)
public class DyPlatformSeed implements ApplicationRunner {

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        ensureColumn("dy_monitor", "platform",
                "ALTER TABLE dy_monitor ADD COLUMN platform varchar(8) NOT NULL DEFAULT 'dy' COMMENT '视频平台：dy抖音，ks快手' AFTER video_id");
        ensureColumn("dy_comment", "platform",
                "ALTER TABLE dy_comment ADD COLUMN platform varchar(8) NOT NULL DEFAULT 'dy' COMMENT '视频平台：dy抖音，ks快手' AFTER video_id");
        ensureColumn("dy_comment_config", "platform",
                "ALTER TABLE dy_comment_config ADD COLUMN platform varchar(8) NOT NULL DEFAULT 'dy' COMMENT '视频平台：dy抖音，ks快手' AFTER tenant_code");
        jdbcTemplate.update("UPDATE dy_monitor SET platform = 'dy' WHERE platform IS NULL OR platform = ''");
        jdbcTemplate.update("UPDATE dy_comment SET platform = 'dy' WHERE platform IS NULL OR platform = ''");
        jdbcTemplate.update("UPDATE dy_comment_config SET platform = 'dy' WHERE platform IS NULL OR platform = ''");
        ensurePlatformUnique();
        jdbcTemplate.update("UPDATE rm_menu2 SET name = '评论监控' WHERE name = '抖音评论监控'");
    }

    private void ensureColumn(String table, String column, String alterSql) {
        Integer tableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                Integer.class, table);
        if (tableExists == null || tableExists == 0) {
            return;
        }
        Integer columnExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, table, column);
        if (columnExists == null || columnExists == 0) {
            jdbcTemplate.execute(alterSql);
        }
    }

    private void ensurePlatformUnique() {
        Integer oldIndex = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dy_monitor' AND INDEX_NAME = 'uk_dy_monitor_video'",
                Integer.class);
        if (oldIndex != null && oldIndex > 0) {
            jdbcTemplate.execute("ALTER TABLE dy_monitor DROP INDEX uk_dy_monitor_video");
        }
        Integer newIndex = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dy_monitor' AND INDEX_NAME = 'uk_dy_monitor_platform_video'",
                Integer.class);
        if (newIndex == null || newIndex == 0) {
            jdbcTemplate.execute("ALTER TABLE dy_monitor ADD UNIQUE KEY uk_dy_monitor_platform_video (platform, video_id)");
        }
    }
}
