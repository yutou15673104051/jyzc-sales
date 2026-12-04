package com.sbwork.sales.entity;

import com.sbwork.base.entity.BaseEntity;
import com.sbwork.base.persistence.annotate.Column;
import com.sbwork.base.persistence.annotate.Id;
import com.sbwork.base.persistence.annotate.Table;
import com.sbwork.cache.anno.Cache;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;

import java.io.Serializable;
import java.util.Date;

/**
 * 已成交业务。前台宣传只展示已发布的记录。
 */
@Data
@Table(comment = "成交业务")
@EqualsAndHashCode(callSuper = true)
@Cache
public class SalesDeal extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 32, comment = "关联楼盘")
    private String estateId;

    @Column(typePrecis = 100, comment = "楼盘名称")
    private String estateName;

    @Column(typePrecis = 20, comment = "成交日期 yyyy-MM-dd")
    private String dealDate;

    @Column(typePrecis = 50, comment = "成交价")
    private String dealPrice;

    @Column(typePrecis = 50, comment = "建筑面积")
    private String areaSize;

    @Column(typePrecis = 20, comment = "业务模式：代卖/对赌保卖/收购")
    private String bizMode;

    @Column(typePrecis = 200, comment = "标题")
    private String title;

    @Column(jdbcType = JdbcType.CLOB, comment = "正文")
    private String content;

    @Column(typePrecis = 64, comment = "封面附件id")
    private String coverFile;

    @Column(typePrecis = 20, comment = "状态：草稿/已发布")
    private String status;
}
