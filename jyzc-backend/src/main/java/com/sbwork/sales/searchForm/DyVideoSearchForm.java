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
 * 抖音视频搜索。默认按发布时间倒序。
 */
@DefaultOrder(fieldName = {"publishTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class DyVideoSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "抖音视频id")
    @Query(value = QueryType.equal)
    private String videoId;

    @ApiModelProperty(value = "搜索关键词，与标题同一组，满足其一即可")
    @Query(value = QueryType.like, group = "word", fieldName = "keyword")
    private String keyword;

    @ApiModelProperty(value = "标题，与关键词同一组，满足其一即可")
    @Query(value = QueryType.like, group = "word", fieldName = "title")
    private String title;

    @ApiModelProperty(value = "IP属地")
    @Query(value = QueryType.like)
    private String publisherLocation;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
