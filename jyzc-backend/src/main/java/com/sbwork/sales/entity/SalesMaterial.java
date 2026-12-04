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
 * 从公司展板整理出的业务说明。前台只读已发布记录，不展示原图。
 */
@Data
@Table(comment = "公司业务说明")
@EqualsAndHashCode(callSuper = true)
@Cache
public class SalesMaterial extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 30, comment = "分类")
    private String category;

    @Column(typePrecis = 200, comment = "标题")
    private String title;

    @Column(typePrecis = 50, comment = "突出信息，如折扣、税率、步骤号")
    private String highlight;

    @Column(jdbcType = JdbcType.CLOB, comment = "说明")
    private String content;

    @Column(jdbcType = JdbcType.INTEGER, comment = "排序")
    private Integer sortNo;

    @Column(typePrecis = 20, comment = "状态：草稿/已发布")
    private String status;
}
