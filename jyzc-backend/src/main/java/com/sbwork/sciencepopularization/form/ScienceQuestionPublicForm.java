package com.sbwork.sciencepopularization.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 抽题结果。不带正确答案和解析。
 */
@Getter
@Setter
public class ScienceQuestionPublicForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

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
}
