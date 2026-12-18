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
 * 从小红书搜索接口收回来的笔记。
 */
@Data
@Table(comment = "小红书笔记")
@EqualsAndHashCode(callSuper = true)
public class XhsNote extends BaseEntity implements Serializable {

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

    @Column(typePrecis = 64, comment = "小红书笔记id")
    private String noteId;

    @Column(typePrecis = 500, comment = "标题")
    private String title;

    @Column(typePrecis = 50, comment = "发布时间原文")
    private String publishTimeText;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "发布时间")
    private Date publishTime;

    @Column(typePrecis = 100, comment = "搜索关键词")
    private String keyword;

    @Column(typePrecis = 100, comment = "发帖人名称")
    private String publisherName;

    @Column(typePrecis = 50, comment = "发布人位置")
    private String publisherLocation;

    @Column(typePrecis = 800, comment = "笔记链接")
    private String noteUrl;

    @Column(typePrecis = 20, comment = "状态：未联系、联系中、已联系、已加微信、已到访、已成交、已失效")
    private String status;

    @Column(jdbcType = JdbcType.TIMESTAMP, comment = "抓取时间")
    private Date fetchTime;
}
