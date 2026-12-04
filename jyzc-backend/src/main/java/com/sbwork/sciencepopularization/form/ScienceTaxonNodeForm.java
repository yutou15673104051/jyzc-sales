package com.sbwork.sciencepopularization.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点。叶子带名录 id。
 */
@Getter
@Setter
public class ScienceTaxonNodeForm implements Serializable {

    @ApiModelProperty(value = "中文名")
    private String name;

    @ApiModelProperty(value = "拉丁名")
    private String latin;

    @ApiModelProperty(value = "层级：纲/目/科/属/名称")
    private String level;

    @ApiModelProperty(value = "名录主键，只有名称这一级有")
    private String id;

    private List<ScienceTaxonNodeForm> children = new ArrayList<>();
}
