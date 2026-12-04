package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.SalesDeal;
import com.sbwork.sales.form.SalesDealForm;
import org.springframework.stereotype.Component;

/**
 * 成交业务转换
 */
@Component
public class SalesDealConvert extends BaseConvert<SalesDeal, SalesDealForm> {

    @Override
    protected void afterConvertToForm(SalesDeal entity, SalesDealForm form) {
    }

    @Override
    protected void afterConvertToEntity(SalesDealForm form, SalesDeal entity) {
    }
}
