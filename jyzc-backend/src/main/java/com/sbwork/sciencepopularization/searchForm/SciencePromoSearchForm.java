package com.sbwork.sciencepopularization.searchForm;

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
 * 科普宣传材料搜索
 */
@DefaultOrder(
        fieldName = {"topFlag", "publishDate"},
        type = {OrderBy.OrderByType.ASC, OrderBy.OrderByType.DESC}
)
@Getter
@Setter
public class SciencePromoSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    @Query(value = QueryType.equal)
    private String tenantCode;

    @ApiModelProperty(value = "主标题")
    @Query(value = QueryType.like)
    private String title;

    @ApiModelProperty(value = "栏目")
    @Query(value = QueryType.equal)
    private String category;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;

    @ApiModelProperty(value = "发布日期起")
    @Query(value = QueryType.gte, fieldName = "publishDate")
    private String publishDateStart;

    @ApiModelProperty(value = "发布日期止")
    @Query(value = QueryType.lte, fieldName = "publishDate")
    private String publishDateEnd;
}
