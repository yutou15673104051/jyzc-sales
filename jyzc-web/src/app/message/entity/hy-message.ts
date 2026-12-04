import {BaseForm} from '@hy/base/core';
import {STData} from '@delon/abc/st';

/**
 * 消息通知
 */
export interface HyMessage extends BaseForm, STData {

    /**
     * 主键
     */
    messageId?: string;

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
    sendUserId?: string;

    /**
     * 发送时间
     */
    sendTime?: string;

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
