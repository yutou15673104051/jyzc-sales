import {Component} from '@angular/core';
import {SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {BaseService} from '@hy/base/core';
import {AnimalDirectory} from '../entity/animal-directory';
import {AnimalDirectorySearchForm} from '../entity/animal-directory-search-form';
import {AnimalDirectoryService} from '../service/animal-directory.service';
import {SysAttachmentUploadAlainComponent, SysAttachmentUploadSchema} from '../../../sys-attachment';

const WORK_STATUS = [
    {label: '在职', value: '在职'},
    {label: '离职', value: '离职'}
];

@Component({
    selector: 'animal-directory',
    templateUrl: './animal-directory.component.html',
    styleUrls: ['./animal-directory.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: AnimalDirectoryService
        }
    ]
})
export class AnimalDirectoryComponent {

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '姓名', index: 'name', width: 100, className: 'text-center word-wrap'},
        {title: '手机', index: 'mobile', width: 120, className: 'text-center word-wrap'},
        {title: '岗位', index: 'jobTitle', width: 100, className: 'text-center word-wrap'},
        {title: '所属门店', index: 'storeName', width: 140, className: 'text-center word-wrap'},
        {title: '在职状态', index: 'workStatus', width: 90, className: 'text-center word-wrap'},
        {title: '擅长业务', index: 'skills', width: 180, className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: AnimalDirectorySearchForm = {
        deleteFlag: false
    };

    searchFormSchema: SFSchema = {
        properties: {
            name: {type: 'string', title: '姓名'},
            jobTitle: {type: 'string', title: '岗位'},
            workStatus: {
                type: 'string',
                title: '在职状态',
                enum: WORK_STATUS,
                ui: {widget: 'select', allowClear: true}
            }
        }
    };

    constructor(private animalDirectoryService: AnimalDirectoryService) {
        this.schema = this.buildSchema();
    }

    recordWrapper(value: AnimalDirectory): AnimalDirectory {
        value.photoIds = value.photo || '';
        if (!value.workStatus) {
            value.workStatus = '在职';
        }
        return value;
    }

    commitWrapper(value: AnimalDirectory): AnimalDirectory {
        const next: AnimalDirectory = {
            ...value,
            photo: value.photoIds || null,
            deleteFlag: false
        };
        delete next.photoIds;
        return next;
    }

    private buildSchema(): SFSchema {
        return {
            properties: {
                id: {type: 'string', ui: {hidden: true}},
                version: {type: 'number', ui: {hidden: true}},
                name: {type: 'string', title: '姓名', ui: half()},
                mobile: {type: 'string', title: '手机', ui: half()},
                jobTitle: {type: 'string', title: '岗位', ui: half()},
                storeName: {type: 'string', title: '所属门店', ui: half()},
                workStatus: {
                    type: 'string',
                    title: '在职状态',
                    enum: WORK_STATUS,
                    ui: half({widget: 'select'})
                },
                skills: {
                    type: 'string',
                    title: '擅长业务',
                    ui: {
                        grid: {span: 24},
                        placeholder: '代卖、对赌保卖、收购，多项用顿号分隔'
                    }
                },
                summary: {
                    type: 'string',
                    title: '简介',
                    ui: {widget: 'textarea', autosize: {minRows: 4, maxRows: 8}, grid: {span: 24}}
                },
                photoIds: {
                    type: 'string',
                    title: '照片',
                    ui: {
                        widget: SysAttachmentUploadAlainComponent.KEY,
                        baseAttachmentService: this.animalDirectoryService,
                        accept: 'image/*',
                        fileType: 'image/png,image/jpeg,image/gif,image/bmp,image/webp',
                        multiple: false,
                        grid: {span: 24}
                    } as SysAttachmentUploadSchema
                }
            },
            ui: {spanLabelFixed: 120, grid: {gutter: 16}},
            required: ['name', 'workStatus']
        };
    }
}

function half(ui: {[key: string]: any} = {}): any {
    return {grid: {span: 12}, ...ui};
}
