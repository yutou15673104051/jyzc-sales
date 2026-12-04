import {STData} from '@delon/abc/st';

/**
 * 消息通知
 */
export interface HyMessageRead extends STData {

    messageId?: string;

    userId?: string;

    userName?: string;

}
