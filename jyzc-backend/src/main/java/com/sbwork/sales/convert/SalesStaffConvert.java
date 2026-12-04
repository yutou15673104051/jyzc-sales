package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.SalesStaff;
import com.sbwork.sales.form.SalesStaffForm;
import org.springframework.stereotype.Component;

/**
 * 销售人员转换
 */
@Component
public class SalesStaffConvert extends BaseConvert<SalesStaff, SalesStaffForm> {

    @Override
    protected void afterConvertToForm(SalesStaff entity, SalesStaffForm form) {
    }

    @Override
    protected void afterConvertToEntity(SalesStaffForm form, SalesStaff entity) {
    }
}
