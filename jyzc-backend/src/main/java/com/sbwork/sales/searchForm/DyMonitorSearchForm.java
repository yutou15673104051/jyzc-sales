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
 * 监控池搜索。默认按加入时间倒序。
 */
@DefaultOrder(fieldName = {"addedTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class DyMonitorSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "视频id")
    @Query(value = QueryType.equal)
    private String videoId;

    @ApiModelProperty(value = "视频平台：dy抖音，ks快手")
    @Query(value = QueryType.equal)
    private String platform;

    @ApiModelProperty(value = "视频标题")
    @Query(value = QueryType.like)
    private String title;
}
