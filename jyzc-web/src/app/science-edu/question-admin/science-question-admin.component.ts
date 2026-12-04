import {Component, OnInit, ViewChild} from '@angular/core';
import {SFButton, SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzModalService} from 'ng-zorro-antd/modal';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {SysAttachmentUploadAlainComponent, SysAttachmentUploadSchema} from '../../sys-attachment';
import {ScienceQuestion, ScienceQuestionSearch, ScienceQuestionService} from './science-question.service';

@Component({
    selector: 'science-question-admin',
    templateUrl: './science-question-admin.component.html',
    styleUrls: ['./science-question-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: ScienceQuestionService
        }
    ]
})
export class ScienceQuestionAdminComponent implements OnInit {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    selectedCount = 0;

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '题干', index: 'stem', width: '10%', className: 'text-left word-wrap'},
        {title: '题型', index: 'mediaType', width: '10%', className: 'text-center'},
        {
            title: '答案',
            index: 'answerIndex',
            width: 70,
            className: 'text-center',
            format: (item: ScienceQuestion) => ['A', 'B', 'C', 'D'][item.answerIndex] || ''
        },
        {title: '状态', index: 'status', width: 80, className: 'text-center'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: ScienceQuestionSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            stem: {type: 'string', title: '题干'},
            mediaType: {
                type: 'string',
                title: '题型',
                enum: [
                    {label: '纯文字', value: '无'},
                    {label: '图片题', value: '图片'},
                    {label: '视频题', value: '视频'}
                ],
                ui: {widget: 'select'}
            },
            status: {
                type: 'string',
                title: '状态',
                enum: [
                    {label: '启用', value: '启用'},
                    {label: '停用', value: '停用'}
                ],
                ui: {widget: 'select'}
            }
        }
    };

    constructor(private questionService: ScienceQuestionService,
                private modal: NzModalService,
                private message: NzMessageService) {
    }

    onCheckboxChange = (event: { checkbox?: ScienceQuestion[] }): void => {
        this.selectedCount = event?.checkbox?.length || 0;
    };

    confirmBatch(status: '启用' | '停用'): void {
        const rows = (this.grid?.checkData || []) as ScienceQuestion[];
        const ids = rows.map(item => item?.id).filter((id): id is string => !!id);
        if (!ids.length) {
            return;
        }
        const action = status === '启用' ? '批量启用' : '批量停用';
        this.modal.confirm({
            nzTitle: '提示',
            nzContent: `确定${action}选中的 ${ids.length} 道题？`,
            nzOkText: '确认',
            nzCancelText: '取消',
            nzOnOk: () => new Promise<void>((resolve, reject) => {
                const request = status === '启用'
                    ? this.questionService.enable(ids)
                    : this.questionService.disable(ids);
                request.subscribe(res => {
                    if (res?.success) {
                        this.message.success(`${action}成功`);
                        this.selectedCount = 0;
                        if (this.grid) {
                            this.grid.checkData = [];
                        }
                        this.grid?.reload();
                        resolve();
                    } else {
                        this.message.error(res?.errorMessage || `${action}失败`);
                        reject();
                    }
                }, () => {
                    this.message.error(`${action}失败`);
                    reject();
                });
            })
        });
    }

    ngOnInit(): void {
        this.updateSchema();
    }

    recordWrapper = (row: ScienceQuestion): ScienceQuestion => {
        const value = {...row};
        if (!value.mediaType) {
            value.mediaType = '无';
        }
        if (!value.status) {
            value.status = '启用';
        }
        this.questionService.previewAsVideo = value.mediaType === '视频';
        this.updateSchema();
        return value;
    };

    commitWrapper = (value: ScienceQuestion): ScienceQuestion => {
        const mediaType = value.mediaType || '无';
        return {
            ...value,
            mediaType,
            mediaFile: mediaType === '无' ? '' : (value.mediaFile || ''),
            status: value.status || '启用',
            answerIndex: value.answerIndex === undefined || value.answerIndex === null
                ? undefined
                : Number(value.answerIndex)
        };
    };

    private updateSchema(): void {
        this.schema = {
            properties: {
                id: {type: 'string', ui: {hidden: true}},
                version: {type: 'number', ui: {hidden: true}},
                stem: {type: 'string', title: '题干', ui: {widget: 'textarea', autosize: {minRows: 3}}},
                mediaType: {
                    type: 'string',
                    title: '题干媒体',
                    enum: [
                        {label: '无', value: '无'},
                        {label: '图片', value: '图片'},
                        {label: '视频', value: '视频'}
                    ],
                    ui: {widget: 'select'},
                    default: '无'
                },
                mediaFile: {
                    type: 'string',
                    title: '图片或视频',
                    ui: {
                        widget: SysAttachmentUploadAlainComponent.KEY,
                        baseAttachmentService: this.questionService,
                        accept: 'image/*,video/mp4,video/*',
                        fileType: 'image/png,image/jpeg,image/gif,image/webp,video/mp4',
                        multiple: false,
                        optionalHelp: '图片题上传一张图，视频题上传一个视频。',
                        visibleIf: {
                            mediaType: ['图片', '视频']
                        }
                    } as SysAttachmentUploadSchema
                },
                optionA: {type: 'string', title: '选项A'},
                optionB: {type: 'string', title: '选项B'},
                optionC: {type: 'string', title: '选项C'},
                optionD: {type: 'string', title: '选项D'},
                answerIndex: {
                    type: 'number',
                    title: '正确答案',
                    enum: [
                        {label: 'A', value: 0},
                        {label: 'B', value: 1},
                        {label: 'C', value: 2},
                        {label: 'D', value: 3}
                    ],
                    ui: {widget: 'select'}
                },
                explanation: {type: 'string', title: '解析', ui: {widget: 'textarea', autosize: {minRows: 2}}},
                status: {
                    type: 'string',
                    title: '状态',
                    enum: [
                        {label: '启用', value: '启用'},
                        {label: '停用', value: '停用'}
                    ],
                    ui: {widget: 'select'},
                    default: '启用'
                }
            },
            required: ['stem', 'optionA', 'optionB', 'optionC', 'optionD', 'answerIndex']
        };
    }
}
