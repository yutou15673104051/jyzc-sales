package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 刷新进行中的进度：已完成的视频数 / 监控池视频总数。
 */
@Getter
@Setter
public class DyCommentRefreshProgressForm implements Serializable {

    @ApiModelProperty(value = "已完成的视频数")
    private int done;

    @ApiModelProperty(value = "监控池视频总数")
    private int total;

    @ApiModelProperty(value = "是否仍在刷新")
    private boolean running;
}
