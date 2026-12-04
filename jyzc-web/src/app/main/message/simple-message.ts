export interface SimpleMessage {

    /**
     * 主键
     */
    id: string;
    /**
     * 主键
     */
    messageId: string;

    /**
     * 主题
     */
    topic: string;

    /**
     * 类型
     */
    type: string;

    /**
     * 内容
     */
    content: string;

    sendUserName: string;

    /**
     * 发送时间
     */
    sendTime: string;

    /**
     * 消息来源
     */
    sourceForm: string;

    readTime: string;
}
