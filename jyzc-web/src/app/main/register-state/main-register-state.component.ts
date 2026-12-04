import {AfterViewInit, Component, ElementRef, OnInit, Renderer2} from '@angular/core';
import {FormBuilder, ReactiveFormsModule} from '@angular/forms';
import {ActivatedRoute} from '@angular/router';
import {MainService} from '@hy/main/core';
import {CommonModule} from "@angular/common";
import {NzFormModule} from "ng-zorro-antd/form";
import {NzInputModule} from "ng-zorro-antd/input";
import {NzSelectModule} from "ng-zorro-antd/select";
import {NzButtonModule} from "ng-zorro-antd/button";
import {NzCheckboxModule} from "ng-zorro-antd/checkbox";
import {STData} from "@delon/abc/st";
import {BaseDetailModule} from "@hy/base/detail";
import {SFObjectWidgetSchema, SFSchema} from "@delon/form";
import {environment} from "src/environments/environment";
import { SysAttachmentUploadAlainComponent, SysAttachmentUploadAlainModule, SysAttachmentUploadSchema } from '@hy/sys/sys-attachment';

@Component({
    selector: 'main-register-state',
    templateUrl: './main-register-state.component.html',
    styleUrls: ['./main-register-state.component.less'],
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, NzFormModule, NzInputModule
        , NzSelectModule, NzButtonModule, NzCheckboxModule, BaseDetailModule,
        SysAttachmentUploadAlainModule
    ]
})
export class MainRegisterStateComponent implements OnInit, AfterViewInit {

    state: STData;

    schema?: SFSchema = {
        type: 'object',
        properties: {
            userName: {
                type: 'string',
                title: '申请单位',
                ui: {
                    widget: 'text',
                }
            },
            prop: {
                type: 'object',
                properties: {
                    mainUser: {
                        type: 'string',
                        title: '联系人',
                        ui: {
                            widget: 'text'
                        }
                    },
                    tel: {
                        type: 'string',
                        title: '联系电话',
                        ui: {
                            widget: 'text'
                        }
                    },
                    email: {
                        type: 'string',
                        title: '邮件地址',
                        ui: {
                            widget: 'text'
                        }
                    },
                    imageId: {
                        type: 'string',
                        title: '信用人代码证',
                        ui: {
                            widget: SysAttachmentUploadAlainComponent.KEY,
                            accept: 'image/*',
                            baseAttachmentServiceUrl: `${environment.baseServerUrl}ou/public`,
                            nzShowUploadList: {
                                showPreviewIcon: true
                            }
                        } as SysAttachmentUploadSchema
                    },
                }
            },
            createTime: {
                type: 'string',
                title: '申请时间',
                ui: {
                    widget: 'text',

                }
            },
            state: {
                type: 'string',
                title: '审核状态',
                ui: {
                    widget: 'text',

                }
            },
            lastModifyTime: {
                type: 'string',
                title: '审核时间',
                ui: {
                    widget: 'text',

                }
            }
        },
        ui: {
            spanLabel: 8,
            spanControl: 16
        }
    } as SFSchema;

    constructor(private fb: FormBuilder,
                private activatedRoute: ActivatedRoute,
                private el: ElementRef,
                private renderer2: Renderer2,
                private mainService: MainService) {

    }

    ngOnInit(): void {
        this.activatedRoute.queryParams.subscribe(value => {
            let key = value['key'];
            if (key) {
               /* this.publicUserService.registerState(key).subscribe(returnForm => {
                    if (returnForm.success) {
                        this.state = returnForm.message;
                        this.state['prop'] = JSON.parse(this.state['properties'])
                        if (this.state['confirmState'] === true) {
                            this.state['state'] = '已通过';
                        } else if (this.state['confirmState'] === false) {
                            this.state['state'] = '未通过！' + this.state['confirmMessage'];
                        } else {
                            this.state['state'] = '待审核';
                        }
                    }
                })*/
            }else{
                this.state = {
                }
            }
        })
    }

    ngAfterViewInit(): void {
    }
}
