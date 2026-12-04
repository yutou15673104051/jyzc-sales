package com.sbwork.sciencepopularization.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 科普题目
 */
@Getter
@Setter
public class ScienceQuestionForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "乐观锁")
    private Integer version;

    @ApiModelProperty(value = "删除标志")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    @ApiModelProperty(value = "题干")
    private String stem;

    @ApiModelProperty(value = "题干媒体：无/图片/视频")
    private String mediaType;

    @ApiModelProperty(value = "题干媒体附件id")
    private String mediaFile;

    @ApiModelProperty(value = "选项A")
    private String optionA;

    @ApiModelProperty(value = "选项B")
    private String optionB;

    @ApiModelProperty(value = "选项C")
    private String optionC;

    @ApiModelProperty(value = "选项D")
    private String optionD;

    @ApiModelProperty(value = "正确答案下标，0=A")
    private Integer answerIndex;

    @ApiModelProperty(value = "解析")
    private String explanation;

    @ApiModelProperty(value = "状态：启用/停用")
    private String status;
}
