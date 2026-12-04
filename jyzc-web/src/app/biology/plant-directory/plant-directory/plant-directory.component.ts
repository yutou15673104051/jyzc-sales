import {Component} from '@angular/core';
import {SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {BaseService} from '@hy/base/core';
import {PlantDirectory} from '../entity/plant-directory';
import {PlantDirectorySearchForm} from '../entity/plant-directory-search-form';
import {PlantDirectoryService} from '../service/plant-directory.service';
import {SysAttachmentUploadAlainComponent, SysAttachmentUploadSchema} from '../../../sys-attachment';

export const SALES_BIZ_MODES = [
    {label: '代卖', value: '代卖'},
    {label: '对赌保卖', value: '对赌保卖'},
    {label: '收购', value: '收购'}
];

const ESTATE_STATUS = [
    {label: '在谈', value: '在谈'},
    {label: '在售', value: '在售'},
    {label: '已成交', value: '已成交'}
];

const PROPERTY_TYPES = [
    {label: '住宅', value: '住宅'},
    {label: '公寓', value: '公寓'},
    {label: '商铺', value: '商铺'},
    {label: '别墅', value: '别墅'}
];

@Component({
    selector: 'plant-directory',
    templateUrl: './plant-directory.component.html',
    styleUrls: ['./plant-directory.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: PlantDirectoryService
        }
    ]
})
export class PlantDirectoryComponent {

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '楼盘名称', index: 'name', width: 140, className: 'text-center word-wrap'},
        {title: '区域', index: 'district', width: 90, className: 'text-center word-wrap'},
        {title: '物业类型', index: 'propertyType', width: 90, className: 'text-center word-wrap'},
        {title: '户型', index: 'layout', width: 80, className: 'text-center word-wrap'},
        {title: '建筑面积', index: 'areaSize', width: 90, className: 'text-center word-wrap'},
        {title: '挂牌价', index: 'listPrice', width: 90, className: 'text-center word-wrap'},
        {title: '业务模式', index: 'bizMode', width: 100, className: 'text-center word-wrap'},
        {title: '状态', index: 'status', width: 80, className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: PlantDirectorySearchForm = {
        deleteFlag: false
    };

    searchFormSchema: SFSchema = {
        properties: {
            name: {type: 'string', title: '楼盘名称'},
            district: {type: 'string', title: '区域'},
            status: {
                type: 'string',
                title: '状态',
                enum: ESTATE_STATUS,
                ui: {widget: 'select', allowClear: true}
            },
            bizMode: {
                type: 'string',
                title: '业务模式',
                enum: SALES_BIZ_MODES,
                ui: {widget: 'select', allowClear: true}
            }
        }
    };

    constructor(private plantDirectoryService: PlantDirectoryService) {
        this.schema = this.buildSchema();
    }

    recordWrapper(value: PlantDirectory): PlantDirectory {
        value.coverIds = value.coverFile || '';
        if (!value.status) {
            value.status = '在谈';
        }
        return value;
    }

    commitWrapper(value: PlantDirectory): PlantDirectory {
        const next: PlantDirectory = {
            ...value,
            coverFile: value.coverIds || null,
            deleteFlag: false
        };
        delete next.coverIds;
        return next;
    }

    private buildSchema(): SFSchema {
        return {
            properties: {
                id: {type: 'string', ui: {hidden: true}},
                version: {type: 'number', ui: {hidden: true}},
                name: {type: 'string', title: '楼盘名称', ui: half()},
                district: {type: 'string', title: '区域', ui: half()},
                address: {type: 'string', title: '地址', ui: {grid: {span: 24}}},
                propertyType: {
                    type: 'string',
                    title: '物业类型',
                    enum: PROPERTY_TYPES,
                    ui: half({widget: 'select', allowClear: true})
                },
                layout: {type: 'string', title: '户型', ui: half()},
                areaSize: {type: 'string', title: '建筑面积', ui: half()},
                listPrice: {type: 'string', title: '挂牌价', ui: half()},
                bizMode: {
                    type: 'string',
                    title: '业务模式',
                    enum: SALES_BIZ_MODES,
                    ui: half({widget: 'select', allowClear: true})
                },
                status: {
                    type: 'string',
                    title: '状态',
                    enum: ESTATE_STATUS,
                    ui: half({widget: 'select'})
                },
                summary: {
                    type: 'string',
                    title: '简介',
                    ui: {widget: 'textarea', autosize: {minRows: 4, maxRows: 8}, grid: {span: 24}}
                },
                coverIds: {
                    type: 'string',
                    title: '封面',
                    ui: {
                        widget: SysAttachmentUploadAlainComponent.KEY,
                        baseAttachmentService: this.plantDirectoryService,
                        accept: 'image/*',
                        fileType: 'image/png,image/jpeg,image/gif,image/bmp,image/webp',
                        multiple: false,
                        grid: {span: 24}
                    } as SysAttachmentUploadSchema
                }
            },
            ui: {spanLabelFixed: 120, grid: {gutter: 16}},
            required: ['name', 'status']
        };
    }
}

function half(ui: {[key: string]: any} = {}): any {
    return {grid: {span: 12}, ...ui};
}
