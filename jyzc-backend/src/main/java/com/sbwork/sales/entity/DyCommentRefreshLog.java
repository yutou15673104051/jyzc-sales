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
 * 一次「刷新最新评论」的执行记录。
 */
@Data
@Table(comment = "抖音评论刷新记录")
@EqualsAndHashCode(callSuper = true)
public class DyCommentRefreshLog extends BaseEntity implements Serializable {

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

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "执行时间")
    private Date executeTime;

    @Column(jdbcType = JdbcType.INTEGER, comment = "当天第几次执行")
    private Integer daySeq;

    @Column(jdbcType = JdbcType.INTEGER, comment = "本次新增评论数")
    private Integer insertedCount;

    @Column(typePrecis = 1, comment = "是否成功")
    private Boolean success;

    @Column(typePrecis = 500, comment = "失败原因")
    private String errorMessage;
}
