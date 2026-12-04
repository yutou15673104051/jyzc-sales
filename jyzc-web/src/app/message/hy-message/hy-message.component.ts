import {Component, OnInit} from '@angular/core';
import {SFSchema, SFTextareaWidgetSchema} from '@delon/form';
import {HyMessage} from '../entity/hy-message';
import {STColumn} from "@delon/abc/st";
import {NzMessageService} from "ng-zorro-antd/message";
import {HyMessageService} from "../service/hy-message.service";
import {OuOrgUserTreeSelectAlainComponent, OuOrgUserTreeSelectAlainSchema} from "@hy/ou/ou-org-user-tree-select-alain";
import {BaseService} from "@hy/base/core";

@Component({
    selector: 'hy-message',
    templateUrl: './hy-message.component.html',
    styleUrls: ['./hy-message.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: HyMessageService
        }
    ]
})
export class HyMessageComponent implements OnInit {

    columns: STColumn[] = [
        {
            title: '',
            type: 'checkbox',
            index: 'messageId',
            width: 40,
        }, {
            title: '主题',
            index: 'topic',
            width: 300,
            className: 'text-center word-wrap'
        }, {
            title: '发送人',
            index: 'sendUserName',
            width: 100,
            className: 'text-center word-wrap'
        }, {
            title: '发送时间',
            index: 'sendTime',
            width: 140,
            className: 'text-center word-wrap'
        }, {
            title: '发布状态',
            index: 'state',
            width: 110,
            className: 'text-center word-wrap',
            format: (v: HyMessage) => {
                if (v.state === 'PUBLISHED') {
                    return '已发布';
                } else if (v.state === 'SAVED') {
                    return '暂时保存';
                } else {
                    return '-';
                }
            }
        }, {
            title: '消息来源',
            index: 'sourceForm',
            width: 100,
            className: 'text-center word-wrap',
            format: (v: HyMessage) => {
                if (v.sourceForm === 'MANUAL') {
                    return '手动发送';
                } else if (v.sourceForm === 'DEVICE') {
                    return '设备告警';
                } else {
                    return '-';
                }
            }
        }, {
            title: '操作区',
            index: 'op',
            width: 110,
            className: 'text-center word-wrap'
        }
    ];

    schema: SFSchema = {
        properties: {}
    };

    showMessageReadPanel = false;

    constructor(
        private message: NzMessageService,
        private hyMessageService: HyMessageService) {
    }

    ngOnInit(): void {
    }

    recordWrapper(v: HyMessage) {
        this.updateSchema(v);
        return v;
    }

    updateSchema(v: HyMessage) {
        if (!v.type) {
            v.type = 'NOTICE';
        }
        if (!v.sourceForm) {
            v.sourceForm = 'MANUAL';
        }
        this.schema = {
            properties: {
                messageId: {
                    type: 'string',
                    ui: {
                        hidden: true
                    }
                },
                type: {
                    type: 'string',
                    title: '类型',
                    enum: [{
                        label: '系统消息',
                        value: 'SYSTEM',
                    }, {
                        label: '告警',
                        value: 'WARNING',
                    }],
                    ui: {
                        widget: 'radio'
                    },
                    default: 'SYSTEM'
                },
                topic: {
                    type: 'string',
                    title: '主题'
                },
                content: {
                    type: 'string',
                    title: '内容',
                    ui: {
                        widget: 'textarea',
                        autosize: {
                            minRows: 3,
                        }
                    } as SFTextareaWidgetSchema
                },
                receiveUserIds: {
                    type: 'string',
                    title: '接收人',
                    ui: {
                        widget: OuOrgUserTreeSelectAlainComponent.KEY,
                        checkable: true,
                        valueType: 'string',
                        searchConfig: {

                            /**
                             * 查询子机构
                             */
                            searchSubOrg: true,

                            /**
                             * 查询分组及部门
                             */
                            searchDept: true,

                            /**
                             * 查询用户
                             */
                            searchUser: true
                        }
                    } as OuOrgUserTreeSelectAlainSchema
                },
                sourceForm: {
                    type: 'string',
                    title: '消息来源',
                    enum: [{
                        label: '设备告警',
                        value: 'DEVICE',
                    }, {
                        label: '手动发送',
                        value: 'MANUAL',
                    }],
                    ui: {
                        widget: 'radio',
                        visibleIf: {
                            messageId: (s) => {
                                return !!s;
                            }
                        }
                    },
                    readOnly: true,
                    default: 'MANUAL'
                },
                state: {
                    type: 'string',
                    title: '操作方式',
                    enum: [{
                        label: '直接发布',
                        value: 'PUBLISHED',
                    }, {
                        label: '暂时保存',
                        value: 'SAVED',
                    }],
                    ui: {
                        widget: 'radio',
                        visibleIf: {
                            state: (s) => {
                                return v.state !== 'PUBLISHED';
                            }
                        }
                    },
                    default: 'PUBLISHED'
                },
            },
            required: ['topic']
        };
    }
}
