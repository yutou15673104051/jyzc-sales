package com.sbwork.sciencepopularization.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 当次判分结果，不落库。
 */
@Getter
@Setter
public class ScienceExamResultForm implements Serializable {

    @ApiModelProperty(value = "得分，每题10分")
    private Integer score;

    @ApiModelProperty(value = "满分")
    private Integer fullScore;

    @ApiModelProperty(value = "答对题数")
    private Integer correct;

    @ApiModelProperty(value = "题目总数")
    private Integer total;

    @ApiModelProperty(value = "逐题结果")
    private List<Item> items = new ArrayList<>();

    @Getter
    @Setter
    public static class Item implements Serializable {

        private String id;

        private String stem;

        private String mediaType;

        private String mediaFile;

        private String optionA;

        private String optionB;

        private String optionC;

        private String optionD;

        @ApiModelProperty(value = "用户选择的下标")
        private Integer selected;

        @ApiModelProperty(value = "正确下标")
        private Integer answerIndex;

        private Boolean right;

        private String explanation;
    }
}
