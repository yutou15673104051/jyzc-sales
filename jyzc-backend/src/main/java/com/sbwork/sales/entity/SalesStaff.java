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
 * 销售人员名录。客户名录另做，不放在这张表。
 */
@Data
@Table(comment = "销售人员名录")
@EqualsAndHashCode(callSuper = true)
@Cache
public class SalesStaff extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 50, comment = "姓名")
    private String name;

    @Column(typePrecis = 20, comment = "手机")
    private String mobile;

    @Column(typePrecis = 50, comment = "岗位")
    private String jobTitle;

    @Column(typePrecis = 100, comment = "所属门店")
    private String storeName;

    @Column(typePrecis = 20, comment = "在职状态：在职/离职")
    private String workStatus;

    @Column(typePrecis = 100, comment = "擅长业务，多项用顿号分隔：代卖、对赌保卖、收购")
    private String skills;

    @Column(jdbcType = JdbcType.CLOB, comment = "简介")
    private String summary;

    @Column(typePrecis = 64, comment = "照片附件id")
    private String photo;
}
