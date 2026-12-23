package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.DyMonitor;
import com.sbwork.sales.form.DyMonitorForm;
import com.sbwork.sales.support.VideoPlatform;
import com.sbwork.sales.support.XhsPublishTime;
import org.springframework.stereotype.Component;

/**
 * 监控池转换。时间字段在库里是日期，返回给表格的是文本。
 */
@Component
public class DyMonitorConvert extends BaseConvert<DyMonitor, DyMonitorForm> {

    @Override
    protected void afterConvertToForm(DyMonitor entity, DyMonitorForm form) {
        if (entity == null || form == null) {
            return;
        }
        form.setAddedTimeLabel(XhsPublishTime.label(entity.getAddedTime()));
        form.setLastRefreshTimeLabel(XhsPublishTime.label(entity.getLastRefreshTime()));
        form.setPublisherName(entity.getPublisherName() == null ? "" : entity.getPublisherName());
        form.setTitle(entity.getTitle() == null ? "" : entity.getTitle());
        form.setVideoUrl(entity.getVideoUrl() == null ? "" : entity.getVideoUrl());
        form.setPlatform(VideoPlatform.normalize(entity.getPlatform()));
        form.setPlatformLabel(VideoPlatform.label(entity.getPlatform()));
        form.setNewCommentCount(entity.getNewCommentCount() == null ? 0 : entity.getNewCommentCount());
        form.setRecent3DayCommentCount(0);
    }

    @Override
    protected void afterConvertToEntity(DyMonitorForm form, DyMonitor entity) {
    }
}
