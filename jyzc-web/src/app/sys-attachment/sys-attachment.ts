import {BaseForm} from '@hy/base/core';
import {STData} from '@delon/abc/st';

/**
 * 机构
 */
export interface SysAttachment extends BaseForm, STData {
    /**
     * id
     */
    id?: string;

    /**
     * 名称
     */
    fileName?: string;

    /**
     * 文件类型
     */
    fileType?: string;

    /**
     * 是否图片
     */
    picture?: boolean;

    /**
     * 缩略图地址
     */
    targetAddress200?: string;

    /**
     * 文件描述
     */
    description?: string;

    /**
     * 文件路径
     */
    targetAddress?: string;

    /**
     * 被确认
     */
    confirm?: boolean;

}
