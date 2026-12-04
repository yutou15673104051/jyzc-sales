package com.sbwork.sciencepopularization.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sciencepopularization.entity.ScienceQuestion;
import com.sbwork.sciencepopularization.form.ScienceQuestionForm;
import org.springframework.stereotype.Component;

/**
 * 科普题目转换
 */
@Component
public class ScienceQuestionConvert extends BaseConvert<ScienceQuestion, ScienceQuestionForm> {

    @Override
    protected void afterConvertToForm(ScienceQuestion entity, ScienceQuestionForm form) {
    }

    @Override
    protected void afterConvertToEntity(ScienceQuestionForm form, ScienceQuestion entity) {
    }
}
