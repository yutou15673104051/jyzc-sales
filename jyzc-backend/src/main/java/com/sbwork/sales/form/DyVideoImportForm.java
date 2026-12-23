package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 一次 curl 导入的结果。
 */
@Getter
@Setter
public class DyVideoImportForm implements Serializable {

    @ApiModelProperty(value = "搜索关键词")
    private String keyword;

    @ApiModelProperty(value = "实际请求过的关键词")
    private String keywords;

    @ApiModelProperty(value = "页码")
    private Integer page;

    @ApiModelProperty(value = "本次视频条数")
    private int fetched;

    @ApiModelProperty(value = "新写入条数")
    private int inserted;

    @ApiModelProperty(value = "已存在而跳过的条数")
    private int skipped;

    @ApiModelProperty(value = "入库前被智能筛选丢掉的条数")
    private int filtered;

    @ApiModelProperty(value = "失败原因，空表示成功")
    private String error;
}
