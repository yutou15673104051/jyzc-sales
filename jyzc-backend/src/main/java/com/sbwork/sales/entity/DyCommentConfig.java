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
 * 保存下来的评论列表 curl。刷新时只替换视频 id。
 */
@Data
@Table(comment = "评论接口配置")
@EqualsAndHashCode(callSuper = true)
public class DyCommentConfig extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 8, comment = "视频平台：dy抖音，ks快手")
    private String platform;

    @Column(jdbcType = JdbcType.CLOB, comment = "评论接口 curl")
    private String curlText;

    @Column(typePrecis = 64, comment = "curl 里的视频id")
    private String awemeId;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "保存时间")
    private Date saveTime;
}
