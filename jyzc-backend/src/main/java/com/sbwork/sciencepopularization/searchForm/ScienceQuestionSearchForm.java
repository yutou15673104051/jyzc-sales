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
 * 科普题库搜索
 */
@DefaultOrder(type = OrderBy.OrderByType.DESC, fieldName = "id")
@Getter
@Setter
public class ScienceQuestionSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    @Query(value = QueryType.equal)
    private String tenantCode;

    @ApiModelProperty(value = "题干")
    @Query(value = QueryType.like)
    private String stem;

    @ApiModelProperty(value = "题干媒体")
    @Query(value = QueryType.equal)
    private String mediaType;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
