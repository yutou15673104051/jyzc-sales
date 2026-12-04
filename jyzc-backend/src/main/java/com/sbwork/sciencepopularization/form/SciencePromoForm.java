package com.sbwork.sciencepopularization.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 科普宣传材料
 */
@Getter
@Setter
public class SciencePromoForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "乐观锁")
    private Integer version;

    @ApiModelProperty(value = "删除标志")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    @ApiModelProperty(value = "封面附件id")
    private String coverFile;

    @ApiModelProperty(value = "主标题")
    private String title;

    @ApiModelProperty(value = "副标题")
    private String subtitle;

    @ApiModelProperty(value = "简介")
    private String summary;

    @ApiModelProperty(value = "详情正文JSON")
    private String content;

    @ApiModelProperty(value = "发布日期 yyyy-MM-dd")
    private String publishDate;

    @ApiModelProperty(value = "素材来源")
    private String source;

    @ApiModelProperty(value = "发布人")
    private String publisher;

    @ApiModelProperty(value = "栏目：科普文章/活动通知/公告")
    private String category;

    @ApiModelProperty(value = "状态：草稿/已发布/已下架")
    private String status;

    @ApiModelProperty(value = "是否置顶：0置顶，1不置顶")
    private Integer topFlag;
}
