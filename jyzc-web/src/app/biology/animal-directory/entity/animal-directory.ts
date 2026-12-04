import {BaseForm} from '@hy/base/core';
import {STData} from '@delon/abc/st';

/**
 * 销售人员。菜单仍挂在原来的人员名录入口上。
 */
export interface AnimalDirectory extends BaseForm, STData {
    id?: string;
    version?: number;
    deleteFlag?: boolean;
    name?: string;
    mobile?: string;
    jobTitle?: string;
    storeName?: string;
    workStatus?: string;
    skills?: string;
    summary?: string;
    photo?: string;
    /** 表单里的照片附件 id，保存时写回 photo */
    photoIds?: string;
}
