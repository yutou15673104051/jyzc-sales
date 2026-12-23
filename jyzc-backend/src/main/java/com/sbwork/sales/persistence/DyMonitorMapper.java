package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.DyMonitor;
import com.sbwork.sales.searchForm.DyMonitorSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 抖音监控池
 */
@Repository
@Mapper
public interface DyMonitorMapper extends BaseMapper<DyMonitor, DyMonitorSearchForm> {
}
