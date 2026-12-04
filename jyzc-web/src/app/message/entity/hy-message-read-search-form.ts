import {Page} from '@hy/base/core';

/**
 * 消息通知搜索对象
 */
export interface HyMessageReadSearchForm extends Page {

    /**
     * 主题
     */
    userId?: string;

    messageId?: string;
}

