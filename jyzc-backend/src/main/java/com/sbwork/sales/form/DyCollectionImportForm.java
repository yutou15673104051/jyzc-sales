package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 一次从收藏列表导入监控池的结果。
 */
@Getter
@Setter
public class DyCollectionImportForm implements Serializable {

    @ApiModelProperty(value = "收藏里读到的视频数")
    private int fetched;

    @ApiModelProperty(value = "新加入监控池的条数")
    private int inserted;

    @ApiModelProperty(value = "已在监控池而跳过的条数")
    private int skipped;

    @ApiModelProperty(value = "失败原因，空表示这一轮没有中断")
    private String error;
}
