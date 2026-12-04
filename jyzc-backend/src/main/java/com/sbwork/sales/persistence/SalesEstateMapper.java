package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.SalesEstate;
import com.sbwork.sales.searchForm.SalesEstateSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 楼盘
 */
@Repository
@Mapper
public interface SalesEstateMapper extends BaseMapper<SalesEstate, SalesEstateSearchForm> {
}
