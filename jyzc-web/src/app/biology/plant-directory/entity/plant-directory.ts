import {BaseForm} from '@hy/base/core';
import {STData} from '@delon/abc/st';

/**
 * 楼盘。菜单仍挂在原来的楼盘名录入口上。
 */
export interface PlantDirectory extends BaseForm, STData {
    id?: string;
    version?: number;
    deleteFlag?: boolean;
    name?: string;
    district?: string;
    address?: string;
    propertyType?: string;
    layout?: string;
    areaSize?: string;
    listPrice?: string;
    bizMode?: string;
    status?: string;
    coverFile?: string;
    summary?: string;
    coverIds?: string;
}
