package com.sbwork.sales.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 已保存的评论 curl 摘要。不把 curl 原文返回给页面。
 */
@Getter
@Setter
public class DyCommentConfigForm implements Serializable {

    @ApiModelProperty(value = "是否已保存任一平台的 curl")
    private boolean saved;

    @ApiModelProperty(value = "刚保存的平台")
    private String platform;

    @ApiModelProperty(value = "curl 里的视频id")
    private String awemeId;

    @ApiModelProperty(value = "保存时间 yyyy-MM-dd HH:mm")
    private String saveTimeLabel;

    @ApiModelProperty(value = "是否已保存抖音评论 curl")
    private boolean dySaved;

    @ApiModelProperty(value = "抖音 curl 里的视频id")
    private String dyAwemeId;

    @ApiModelProperty(value = "抖音 curl 保存时间")
    private String dySaveTimeLabel;

    @ApiModelProperty(value = "是否已保存快手评论 curl")
    private boolean ksSaved;

    @ApiModelProperty(value = "快手 curl 里的视频id")
    private String ksAwemeId;

    @ApiModelProperty(value = "快手 curl 保存时间")
    private String ksSaveTimeLabel;
}
