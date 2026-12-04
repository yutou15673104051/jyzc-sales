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
 * 科普题库。单选题，题干可以不带媒体、带一张图或带一个视频。
 */
@Data
@Table(comment = "科普题库")
@EqualsAndHashCode(callSuper = true)
@Cache
public class ScienceQuestion extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 2000, comment = "题干")
    private String stem;

    @Column(typePrecis = 20, comment = "题干媒体：无/图片/视频")
    private String mediaType;

    @Column(typePrecis = 64, comment = "题干媒体附件id")
    private String mediaFile;

    @Column(typePrecis = 500, comment = "选项A")
    private String optionA;

    @Column(typePrecis = 500, comment = "选项B")
    private String optionB;

    @Column(typePrecis = 500, comment = "选项C")
    private String optionC;

    @Column(typePrecis = 500, comment = "选项D")
    private String optionD;

    @Column(jdbcType = JdbcType.INTEGER, comment = "正确答案下标，0=A")
    private Integer answerIndex;

    @Column(typePrecis = 2000, comment = "解析")
    private String explanation;

    @Column(typePrecis = 20, comment = "状态：启用/停用")
    private String status;
}
