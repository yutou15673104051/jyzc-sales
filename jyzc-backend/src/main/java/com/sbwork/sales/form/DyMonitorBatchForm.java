package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 一次把多条已入库视频加入监控池的结果。
 */
@Getter
@Setter
public class DyMonitorBatchForm implements Serializable {

    @ApiModelProperty(value = "新加入监控池的条数")
    private int inserted;

    @ApiModelProperty(value = "已在监控池而跳过的条数")
    private int skipped;
}
