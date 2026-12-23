package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 一条抖音评论。时间用文本返回，避免前端时区换算。
 */
@Getter
@Setter
public class DyCommentForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "评论id")
    private String commentId;

    @ApiModelProperty(value = "视频id")
    private String videoId;

    @ApiModelProperty(value = "视频平台：dy抖音，ks快手")
    private String platform;

    @ApiModelProperty(value = "平台名称")
    private String platformLabel;

    @ApiModelProperty(value = "视频标题")
    private String videoTitle;

    @ApiModelProperty(value = "视频链接")
    private String videoUrl;

    @ApiModelProperty(value = "评论内容")
    private String content;

    @ApiModelProperty(value = "评论人昵称")
    private String nickname;

    @ApiModelProperty(value = "评论时间 yyyy-MM-dd HH:mm")
    private String commentTimeLabel;

    @ApiModelProperty(value = "IP属地")
    private String ipLocation;

    @ApiModelProperty(value = "状态：未读、已读、已联系")
    private String status;
}
