import {Page} from '@hy/base/core';

/**
 * 销售人员搜索
 */
export interface AnimalDirectorySearchForm extends Page {
    deleteFlag?: boolean;
    name?: string;
    jobTitle?: string;
    workStatus?: string;
    searchAll?: boolean;
}
