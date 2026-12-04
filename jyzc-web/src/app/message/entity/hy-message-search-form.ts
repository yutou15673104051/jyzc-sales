import {Page} from '@hy/base/core';

/**
 * 消息通知搜索对象
 */
export interface HyMessageSearchForm extends Page {

    /**
     * 主题
     */
    topic?: string;

    /**
     * 类型
     */
    type?: string;

    /**
     * 内容
     */
    content?: string;

    /**
     * 发送人
     */
    senderUserId?: string;

    /**
     * 发送时间(大于)
     */
    sendTime1?: string;

    /**
     * 发送时间(小于)
     */
    sendTime2?: string;

    /**
     * 发布状态
     */
    state?: string;

    /**
     * 消息来源
     */
    sourceForm?: string;

    /**
     * 事件标识
     */
    eventId?: string;


}

