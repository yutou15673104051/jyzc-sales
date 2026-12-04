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
 * 楼盘名录。一套档案，用状态区分在谈、在售、已成交。
 */
@Data
@Table(comment = "楼盘名录")
@EqualsAndHashCode(callSuper = true)
@Cache
public class SalesEstate extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 100, comment = "楼盘名称")
    private String name;

    @Column(typePrecis = 50, comment = "区域")
    private String district;

    @Column(typePrecis = 200, comment = "地址")
    private String address;

    @Column(typePrecis = 30, comment = "物业类型")
    private String propertyType;

    @Column(typePrecis = 50, comment = "户型")
    private String layout;

    @Column(typePrecis = 50, comment = "建筑面积")
    private String areaSize;

    @Column(typePrecis = 50, comment = "挂牌价")
    private String listPrice;

    @Column(typePrecis = 20, comment = "业务模式：代卖/对赌保卖/收购")
    private String bizMode;

    @Column(typePrecis = 20, comment = "状态：在谈/在售/已成交")
    private String status;

    @Column(typePrecis = 64, comment = "封面附件id")
    private String coverFile;

    @Column(jdbcType = JdbcType.CLOB, comment = "简介")
    private String summary;
}
