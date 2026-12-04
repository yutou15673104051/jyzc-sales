package com.sbwork.sciencepopularization.entity;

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
 * 科普宣传材料。和一张图里的宣传影像分开存。
 */
@Data
@Table(comment = "科普宣传材料")
@EqualsAndHashCode(callSuper = true)
@Cache
public class SciencePromo extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 64, comment = "封面附件id")
    private String coverFile;

    @Column(typePrecis = 200, comment = "主标题")
    private String title;

    @Column(typePrecis = 300, comment = "副标题")
    private String subtitle;

    @Column(typePrecis = 1000, comment = "简介")
    private String summary;

    @Column(jdbcType = JdbcType.CLOB, comment = "详情正文，JSON数组：段落p、小标题h、插图img、引用q")
    private String content;

    @Column(typePrecis = 20, comment = "发布日期 yyyy-MM-dd")
    private String publishDate;

    @Column(typePrecis = 200, comment = "素材来源")
    private String source;

    @Column(typePrecis = 50, comment = "发布人")
    private String publisher;

    @Column(typePrecis = 20, comment = "栏目：科普文章/活动通知/公告")
    private String category;

    @Column(typePrecis = 20, comment = "状态：草稿/已发布/已下架")
    private String status;

    @Column(jdbcType = JdbcType.INTEGER, defaultValue = "1", comment = "是否置顶：0置顶，1不置顶")
    private Integer topFlag;
}
