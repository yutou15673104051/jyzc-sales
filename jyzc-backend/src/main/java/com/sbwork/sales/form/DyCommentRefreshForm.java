package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 一次刷新监控池评论的结果。
 */
@Getter
@Setter
public class DyCommentRefreshForm implements Serializable {

    @ApiModelProperty(value = "刷新的视频数")
    private int videoCount;

    @ApiModelProperty(value = "本次评论条数")
    private int fetched;

    @ApiModelProperty(value = "新写入条数")
    private int inserted;

    @ApiModelProperty(value = "已存在而跳过的条数")
    private int skipped;

    @ApiModelProperty(value = "失败原因，空表示成功")
    private String error;

    @ApiModelProperty(value = "用户中断了这次拉取")
    private boolean cancelled;

    @ApiModelProperty(value = "今天已执行次数")
    private int todayCount;

    @ApiModelProperty(value = "最后一次执行时间")
    private String lastExecuteLabel;

    @ApiModelProperty(value = "当天累计新增评论数")
    private int totalInserted;
}
