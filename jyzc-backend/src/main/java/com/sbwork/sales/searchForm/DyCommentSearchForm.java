package com.sbwork.sales.searchForm;

import com.sbwork.base.persistence.annotate.DefaultOrder;
import com.sbwork.base.persistence.annotate.Query;
import com.sbwork.base.persistence.query.bean.QueryType;
import com.sbwork.systemConfig.plugin.bean.OrderBy;
import com.sbwork.systemConfig.plugin.bean.Page;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 抖音评论搜索。列表查询会改成未读在前，同一状态内评论时间越晚越前。
 */
@DefaultOrder(fieldName = {"commentTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class DyCommentSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "评论id")
    @Query(value = QueryType.equal)
    private String commentId;

    @ApiModelProperty(value = "视频id")
    @Query(value = QueryType.equal)
    private String videoId;

    @ApiModelProperty(value = "视频平台：dy抖音，ks快手")
    @Query(value = QueryType.equal)
    private String platform;

    @ApiModelProperty(value = "评论内容，与昵称、视频标题同一组")
    @Query(value = QueryType.like, group = "word", fieldName = "content")
    private String content;

    @ApiModelProperty(value = "评论人昵称，与内容、视频标题同一组")
    @Query(value = QueryType.like, group = "word", fieldName = "nickname")
    private String nickname;

    @ApiModelProperty(value = "视频标题，与内容、昵称同一组")
    @Query(value = QueryType.like, group = "word", fieldName = "videoTitle")
    private String videoTitle;

    @ApiModelProperty(value = "IP属地")
    @Query(value = QueryType.like)
    private String ipLocation;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
