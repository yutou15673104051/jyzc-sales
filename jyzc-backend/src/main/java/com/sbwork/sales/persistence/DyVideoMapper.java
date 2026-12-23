package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.DyVideo;
import com.sbwork.sales.searchForm.DyVideoSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 抖音视频
 */
@Repository
@Mapper
public interface DyVideoMapper extends BaseMapper<DyVideo, DyVideoSearchForm> {
}
