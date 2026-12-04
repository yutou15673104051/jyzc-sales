package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.SalesDeal;
import com.sbwork.sales.searchForm.SalesDealSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 成交业务
 */
@Repository
@Mapper
public interface SalesDealMapper extends BaseMapper<SalesDeal, SalesDealSearchForm> {
}
