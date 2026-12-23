package com.sbwork.sales.entity;

import com.sbwork.base.entity.BaseEntity;
import com.sbwork.base.persistence.annotate.Column;
import com.sbwork.base.persistence.annotate.Id;
import com.sbwork.base.persistence.annotate.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;

import java.io.Serializable;
import java.util.Date;

/**
 * 要持续拉评论的视频。
 */
@Data
@Table(comment = "监控池")
@EqualsAndHashCode(callSuper = true)
public class DyMonitor extends BaseEntity implements Serializable {

    @Id
    @Column(typePrecis = 32, comment = "主键")
    private String id;

    @Column(jdbcType = JdbcType.INTEGER, comment = "乐观锁")
    private Integer version;

    @Column(typePrecis = 1, comment = "删除标志")
    private Boolean deleteFlag;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "删除时间")
    private Date deleteTime;

    @Column(typePrecis = 50, comment = "租户code")
    private String tenantCode;

    @Column(typePrecis = 64, comment = "视频id")
    private String videoId;

    @Column(typePrecis = 8, comment = "视频平台：dy抖音，ks快手")
    private String platform;

    @Column(typePrecis = 32, comment = "来源视频主键")
    private String sourceId;

    @Column(typePrecis = 500, comment = "视频标题")
    private String title;

    @Column(typePrecis = 800, comment = "视频链接")
    private String videoUrl;

    @Column(typePrecis = 100, comment = "发帖人名称")
    private String publisherName;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "加入时间")
    private Date addedTime;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "最近刷新时间")
    private Date lastRefreshTime;

    @Column(jdbcType = JdbcType.INTEGER, comment = "加入监控池后累计监控到的评论数")
    private Integer newCommentCount;
}
