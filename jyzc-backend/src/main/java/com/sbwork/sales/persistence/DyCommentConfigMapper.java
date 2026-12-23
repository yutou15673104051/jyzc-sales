package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.DyCommentConfig;
import com.sbwork.sales.searchForm.DyCommentConfigSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 抖音评论接口配置
 */
@Repository
@Mapper
public interface DyCommentConfigMapper extends BaseMapper<DyCommentConfig, DyCommentConfigSearchForm> {
}
