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
 * 小红书笔记搜索。列表还会在服务里再按发布时间倒序排一次，空时间放最后。
 */
@DefaultOrder(fieldName = {"publishTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class XhsNoteSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "小红书笔记id")
    @Query(value = QueryType.equal)
    private String noteId;

    @ApiModelProperty(value = "搜索关键词，与标题同一组，满足其一即可")
    @Query(value = QueryType.like, group = "word", fieldName = "keyword")
    private String keyword;

    @ApiModelProperty(value = "标题，与关键词同一组，满足其一即可")
    @Query(value = QueryType.like, group = "word", fieldName = "title")
    private String title;

    @ApiModelProperty(value = "发布人位置")
    @Query(value = QueryType.like)
    private String publisherLocation;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
