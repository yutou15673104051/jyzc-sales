package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.SalesMaterial;
import com.sbwork.sales.form.SalesMaterialForm;
import org.springframework.stereotype.Component;

/**
 * 公司业务说明转换
 */
@Component
public class SalesMaterialConvert extends BaseConvert<SalesMaterial, SalesMaterialForm> {

    @Override
    protected void afterConvertToForm(SalesMaterial entity, SalesMaterialForm form) {
    }

    @Override
    protected void afterConvertToEntity(SalesMaterialForm form, SalesMaterial entity) {
    }
}
