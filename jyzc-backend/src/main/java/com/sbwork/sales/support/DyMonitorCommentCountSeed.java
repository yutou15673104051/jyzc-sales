package com.sbwork.sales.support;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 给已有监控池补上新增评论数。只回填空值，避免把后来只加不减的累计数改小。
 */
@Component
@Order(1)
public class DyMonitorCommentCountSeed implements ApplicationRunner {

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        Integer tableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dy_monitor'",
                Integer.class);
        if (tableExists == null || tableExists == 0) {
            return;
        }
        Integer columnExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dy_monitor' AND COLUMN_NAME = 'new_comment_count'",
                Integer.class);
        if (columnExists == null || columnExists == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE dy_monitor ADD COLUMN new_comment_count int NULL COMMENT '加入监控池后累计监控到的评论数' AFTER last_refresh_time");
        }
        jdbcTemplate.update(
                "UPDATE dy_monitor m "
                        + "LEFT JOIN ("
                        + "SELECT IFNULL(NULLIF(platform, ''), 'dy') AS platform, video_id, COUNT(*) AS cnt FROM dy_comment WHERE delete_flag = 'N' GROUP BY IFNULL(NULLIF(platform, ''), 'dy'), video_id"
                        + ") c ON c.video_id = m.video_id AND c.platform = IFNULL(NULLIF(m.platform, ''), 'dy') "
                        + "SET m.new_comment_count = IFNULL(c.cnt, 0) "
                        + "WHERE m.new_comment_count IS NULL");
    }
}
