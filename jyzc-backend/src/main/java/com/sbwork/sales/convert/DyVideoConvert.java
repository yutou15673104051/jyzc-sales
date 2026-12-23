package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.DyVideo;
import com.sbwork.sales.form.DyVideoForm;
import com.sbwork.sales.support.XhsPublishTime;
import org.springframework.stereotype.Component;

/**
 * 抖音视频转换。时间字段在库里是日期，返回给表格的是文本。
 */
@Component
public class DyVideoConvert extends BaseConvert<DyVideo, DyVideoForm> {

    @Override
    protected void afterConvertToForm(DyVideo entity, DyVideoForm form) {
        if (entity == null || form == null) {
            return;
        }
        form.setPublishTimeLabel(XhsPublishTime.label(entity.getPublishTime()));
        form.setFetchTimeLabel(XhsPublishTime.label(entity.getFetchTime()));
        form.setPublisherName(entity.getPublisherName() == null ? "" : entity.getPublisherName());
        form.setPublisherLocation(entity.getPublisherLocation() == null ? "" : entity.getPublisherLocation());
        if (form.getStatus() == null || form.getStatus().isEmpty()) {
            form.setStatus("未联系");
        }
    }

    @Override
    protected void afterConvertToEntity(DyVideoForm form, DyVideo entity) {
    }
}
