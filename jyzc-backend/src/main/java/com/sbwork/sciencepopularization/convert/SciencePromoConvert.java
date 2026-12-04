package com.sbwork.sciencepopularization.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sciencepopularization.entity.SciencePromo;
import com.sbwork.sciencepopularization.form.SciencePromoForm;
import org.springframework.stereotype.Component;

/**
 * 科普宣传材料转换
 */
@Component
public class SciencePromoConvert extends BaseConvert<SciencePromo, SciencePromoForm> {

    @Override
    protected void afterConvertToForm(SciencePromo entity, SciencePromoForm form) {
    }

    @Override
    protected void afterConvertToEntity(SciencePromoForm form, SciencePromo entity) {
    }
}
