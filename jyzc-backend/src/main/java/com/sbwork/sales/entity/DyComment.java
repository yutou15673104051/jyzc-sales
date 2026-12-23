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
 * 监控池视频下的一级评论。
 */
@Data
@Table(comment = "评论")
@EqualsAndHashCode(callSuper = true)
public class DyComment extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 64, comment = "评论id")
    private String commentId;

    @Column(typePrecis = 64, comment = "视频id")
    private String videoId;

    @Column(typePrecis = 8, comment = "视频平台：dy抖音，ks快手")
    private String platform;

    @Column(typePrecis = 500, comment = "视频标题")
    private String videoTitle;

    @Column(typePrecis = 800, comment = "视频链接")
    private String videoUrl;

    @Column(typePrecis = 2000, comment = "评论内容")
    private String content;

    @Column(typePrecis = 100, comment = "评论人昵称")
    private String nickname;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "评论时间")
    private Date commentTime;

    @Column(typePrecis = 50, comment = "IP属地")
    private String ipLocation;

    @Column(typePrecis = 20, comment = "状态：未读、已读、已联系")
    private String status;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "抓取时间")
    private Date fetchTime;
}
