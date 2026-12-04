package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.SalesEstate;
import com.sbwork.sales.form.SalesEstateForm;
import org.springframework.stereotype.Component;

/**
 * 楼盘转换
 */
@Component
public class SalesEstateConvert extends BaseConvert<SalesEstate, SalesEstateForm> {

    @Override
    protected void afterConvertToForm(SalesEstate entity, SalesEstateForm form) {
    }

    @Override
    protected void afterConvertToEntity(SalesEstateForm form, SalesEstate entity) {
    }
}
