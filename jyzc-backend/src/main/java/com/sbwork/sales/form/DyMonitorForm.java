package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 监控池里的一条视频。
 */
@Getter
@Setter
public class DyMonitorForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "视频id")
    private String videoId;

    @ApiModelProperty(value = "视频平台：dy抖音，ks快手")
    private String platform;

    @ApiModelProperty(value = "平台名称")
    private String platformLabel;

    @ApiModelProperty(value = "视频标题")
    private String title;

    @ApiModelProperty(value = "视频链接")
    private String videoUrl;

    @ApiModelProperty(value = "发帖人名称")
    private String publisherName;

    @ApiModelProperty(value = "加入时间 yyyy-MM-dd HH:mm")
    private String addedTimeLabel;

    @ApiModelProperty(value = "最近刷新时间 yyyy-MM-dd HH:mm")
    private String lastRefreshTimeLabel;

    @ApiModelProperty(value = "加入监控池后累计监控到的评论数")
    private Integer newCommentCount;

    @ApiModelProperty(value = "近3天评论数，按评论时间的今天、昨天、前天现算")
    private Integer recent3DayCommentCount;
}
