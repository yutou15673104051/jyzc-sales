package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 小红书笔记。时间用文本返回，避免前端时区换算。
 */
@Getter
@Setter
public class XhsNoteForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "小红书笔记id")
    private String noteId;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "发布时间原文")
    private String publishTimeText;

    @ApiModelProperty(value = "发布时间 yyyy-MM-dd HH:mm")
    private String publishTimeLabel;

    @ApiModelProperty(value = "搜索关键词")
    private String keyword;

    @ApiModelProperty(value = "发帖人名称，没有则为空")
    private String publisherName;

    @ApiModelProperty(value = "发布人位置，没有则为空")
    private String publisherLocation;

    @ApiModelProperty(value = "笔记链接")
    private String noteUrl;

    @ApiModelProperty(value = "状态：未联系、联系中、已联系、已加微信、已到访、已成交、已失效")
    private String status;

    @ApiModelProperty(value = "抓取时间 yyyy-MM-dd HH:mm")
    private String fetchTimeLabel;
}
