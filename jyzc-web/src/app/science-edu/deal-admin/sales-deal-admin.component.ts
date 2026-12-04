import {Component, OnInit} from '@angular/core';
import {SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {BaseService} from '@hy/base/core';
import {SysAttachmentUploadAlainComponent, SysAttachmentUploadSchema} from '../../sys-attachment';
import {PlantDirectoryService} from '../../biology/plant-directory/service/plant-directory.service';
import {SALES_BIZ_MODES} from '../../biology/plant-directory/plant-directory/plant-directory.component';
import {SalesDeal, SalesDealSearch, SalesDealService} from './sales-deal.service';

const DEAL_STATUS = [
    {label: '草稿', value: '草稿'},
    {label: '已发布', value: '已发布'}
];

@Component({
    selector: 'sales-deal-admin',
    templateUrl: './sales-deal-admin.component.html',
    providers: [
        {
            provide: BaseService,
            useClass: SalesDealService
        }
    ]
})
export class SalesDealAdminComponent implements OnInit {

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '标题', index: 'title', width: 180, className: 'text-center word-wrap'},
        {title: '楼盘', index: 'estateName', width: 140, className: 'text-center word-wrap'},
        {title: '成交日期', index: 'dealDate', width: 110, className: 'text-center word-wrap'},
        {title: '成交价', index: 'dealPrice', width: 100, className: 'text-center word-wrap'},
        {title: '面积', index: 'areaSize', width: 90, className: 'text-center word-wrap'},
        {title: '业务模式', index: 'bizMode', width: 100, className: 'text-center word-wrap'},
        {title: '状态', index: 'status', width: 80, className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};
    estates: {label: string; value: string}[] = [];

    searchForm: SalesDealSearch = {
        deleteFlag: false
    };

    searchFormSchema: SFSchema = {
        properties: {
            title: {type: 'string', title: '标题'},
            estateName: {type: 'string', title: '楼盘'},
            bizMode: {
                type: 'string',
                title: '业务模式',
                enum: SALES_BIZ_MODES,
                ui: {widget: 'select', allowClear: true}
            },
            status: {
                type: 'string',
                title: '状态',
                enum: DEAL_STATUS,
                ui: {widget: 'select', allowClear: true}
            }
        }
    };

    constructor(private dealService: SalesDealService,
                private estateService: PlantDirectoryService) {
    }

    ngOnInit(): void {
        this.estateService.listAll().subscribe(res => {
            this.estates = (res?.message?.rows || []).map(item => ({
                label: item.name || item.id,
                value: item.id
            }));
            this.schema = this.buildSchema();
        });
        this.schema = this.buildSchema();
    }

    recordWrapper(value: SalesDeal): SalesDeal {
        value.coverIds = value.coverFile || '';
        if (!value.status) {
            value.status = '草稿';
        }
        this.schema = this.buildSchema();
        return value;
    }

    commitWrapper(value: SalesDeal): SalesDeal {
        const estate = this.estates.find(item => item.value === value.estateId);
        const next: SalesDeal = {
            ...value,
            estateName: estate ? estate.label : value.estateName,
            dealDate: this.asDate(value.dealDate),
            coverFile: value.coverIds || null,
            deleteFlag: false
        };
        delete next.coverIds;
        return next;
    }

    private asDate(value: unknown): string {
        if (value instanceof Date && !Number.isNaN(value.getTime())) {
            const month = `${value.getMonth() + 1}`.padStart(2, '0');
            const day = `${value.getDate()}`.padStart(2, '0');
            return `${value.getFullYear()}-${month}-${day}`;
        }
        return typeof value === 'string' ? value : '';
    }

    private buildSchema(): SFSchema {
        return {
            properties: {
                id: {type: 'string', ui: {hidden: true}},
                version: {type: 'number', ui: {hidden: true}},
                title: {type: 'string', title: '标题', ui: {grid: {span: 24}}},
                estateId: {
                    type: 'string',
                    title: '关联楼盘',
                    enum: this.estates,
                    ui: half({widget: 'select', allowClear: true})
                },
                dealDate: {type: 'string', title: '成交日期', ui: half({widget: 'date', format: 'yyyy-MM-dd'})},
                dealPrice: {type: 'string', title: '成交价', ui: half()},
                areaSize: {type: 'string', title: '建筑面积', ui: half()},
                bizMode: {
                    type: 'string',
                    title: '业务模式',
                    enum: SALES_BIZ_MODES,
                    ui: half({widget: 'select'})
                },
                status: {
                    type: 'string',
                    title: '状态',
                    enum: DEAL_STATUS,
                    ui: half({widget: 'select'})
                },
                content: {
                    type: 'string',
                    title: '正文',
                    ui: {widget: 'textarea', autosize: {minRows: 6, maxRows: 12}, grid: {span: 24}}
                },
                coverIds: {
                    type: 'string',
                    title: '封面',
                    ui: {
                        widget: SysAttachmentUploadAlainComponent.KEY,
                        baseAttachmentService: this.dealService,
                        accept: 'image/*',
                        fileType: 'image/png,image/jpeg,image/gif,image/bmp,image/webp',
                        multiple: false,
                        grid: {span: 24}
                    } as SysAttachmentUploadSchema
                }
            },
            ui: {spanLabelFixed: 120, grid: {gutter: 16}},
            required: ['title', 'estateId', 'bizMode', 'status']
        };
    }
}

function half(ui: {[key: string]: any} = {}): any {
    return {grid: {span: 12}, ...ui};
}
