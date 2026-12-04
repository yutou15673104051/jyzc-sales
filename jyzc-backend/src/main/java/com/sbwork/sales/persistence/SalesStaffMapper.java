package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.SalesStaff;
import com.sbwork.sales.searchForm.SalesStaffSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 销售人员
 */
@Repository
@Mapper
public interface SalesStaffMapper extends BaseMapper<SalesStaff, SalesStaffSearchForm> {
}
