import {Page} from '@hy/base/core';

/**
 * 楼盘搜索
 */
export interface PlantDirectorySearchForm extends Page {
    deleteFlag?: boolean;
    name?: string;
    district?: string;
    status?: string;
    bizMode?: string;
    searchAll?: boolean;
}
