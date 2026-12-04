import {AfterViewInit, Component, ElementRef, HostListener, OnInit, Renderer2} from '@angular/core';
import {FormBuilder, FormControl, FormGroup, ReactiveFormsModule} from '@angular/forms';
import {ActivatedRoute, Params, Router} from '@angular/router';
import {MainService} from '@hy/main/core';
import {CommonModule} from "@angular/common";
import {NzFormModule} from "ng-zorro-antd/form";
import {NzInputModule} from "ng-zorro-antd/input";
import {NzSelectModule} from "ng-zorro-antd/select";
import {NzButtonModule} from "ng-zorro-antd/button";
import {NzCheckboxModule} from "ng-zorro-antd/checkbox";
import {NzUploadModule} from "ng-zorro-antd/upload";
import {NzIconModule} from "ng-zorro-antd/icon";
import {BaseDetailModule} from "@hy/base/detail";
import {STData} from "@delon/abc/st";
import {SFCheckboxWidgetSchema, SFSchema, SFStringWidgetSchema} from "@delon/form";
import {BaseService, Page, ReturnForm} from "@hy/base/core";
import {Observable} from "rxjs";
import {
    SysAttachmentUploadAlainComponent,
    SysAttachmentUploadAlainModule,
    SysAttachmentUploadSchema
} from "@hy/sys/sys-attachment";
import {environment} from "src/environments/environment";
import type {SFValue} from "@delon/form/src/interface";
import type {FormProperty, PropertyGroup} from "@delon/form/src/model/form.property";
import {ErrorData} from "@delon/form/src/errors";
import {NzMessageService} from "ng-zorro-antd/message";

@Component({
    selector: 'main-register',
    templateUrl: './main-register.component.html',
    styleUrls: ['./main-register.component.less'],
    standalone: true,
    imports: [
        CommonModule,
        ReactiveFormsModule,
        NzFormModule,
        NzInputModule,
        NzSelectModule,
        NzButtonModule,
        NzCheckboxModule,
        NzUploadModule,
        NzIconModule,
        BaseDetailModule,
        SysAttachmentUploadAlainModule
    ]
})
export class MainRegisterComponent implements OnInit, AfterViewInit {

    errorMessage = "";

    validateForm: FormGroup;

    _loginFor = null;

    titleImageSrc;

    record: STData = {};

    schema?: SFSchema = {
        type: 'object',
        properties: {
            userName: {
                type: 'string',
                title: '申请单位',
                ui: {
                    widget: 'string',
                    placeholder: '请输入建设单位!'
                } as SFStringWidgetSchema
            },

            mainUser: {
                type: 'string',
                title: '联系人',
                ui: {
                    widget: 'string',
                    placeholder: '请输入联系人!'
                } as SFStringWidgetSchema
            },
            tel: {
                type: 'string',
                title: '联系电话',
                ui: {
                    widget: 'string',
                    placeholder: '请输入联系电话!'
                } as SFStringWidgetSchema
            },
            email: {
                type: 'string',
                title: '邮箱',
                format: 'email',
                ui: {
                    widget: 'string',
                    placeholder: '请输入邮箱!'
                } as SFStringWidgetSchema
            },
            password: {
                type: 'string',
                title: '密码',
                ui: {
                    widget: 'string',
                    type: 'password',
                    placeholder: '请输入密码!'
                } as SFStringWidgetSchema
            },
            confirmPassword: {
                type: 'string',
                title: '确认密码',
                ui: {
                    widget: 'string',
                    type: 'password',
                    placeholder: '请输入确认密码!',
                    validator: (value: SFValue, formProperty: FormProperty, form: PropertyGroup): ErrorData[] | Observable<ErrorData[]> => {
                        let password = form.getProperty("password");
                        if (password.value !== value) {
                            return [{
                                keyword: 'confirmPassword',
                                message: '两次输入的密码不一致!'
                            }];
                        }
                        return [];
                    }
                } as SFStringWidgetSchema,
            },
            imageId: {
                type: 'string',
                title: '信用人代码证',
                ui: {
                    widget: SysAttachmentUploadAlainComponent.KEY,
                    accept: 'image/*',
                    baseAttachmentServiceUrl: `${environment.baseServerUrl}ou/public`
                } as SysAttachmentUploadSchema
            },
            agree: {
                type: 'boolean',
                title: '同意协议',
                description: '《用户协议》',
                ui: {
                    widget: 'checkbox',
                    validator: (value: SFValue, formProperty: FormProperty, form: PropertyGroup): ErrorData[] | Observable<ErrorData[]> => {
                        if (!value) {
                            return [{
                                keyword: 'agree',
                                message: '请同意协议!'
                            }];
                        }
                        return [];
                    }
                } as SFCheckboxWidgetSchema
            },
        },
        ui: {
            spanLabel: 9,
            spanControl: 15
        },
        required: [
            'userName',
            'mainUser',
            'tel',
            'email',
            'password',
            'confirmPassword',
            'imageId',
            'agree'
        ]
    } as SFSchema;

    customCommitMethod(record: STData, baseService?: BaseService<STData, Page>): Observable<ReturnForm<any>> {
        const registerUser = Object.assign({}, record);
        registerUser['loginName'] = registerUser['userName'];
        return null;
    }

    commitEvent(returnForm: ReturnForm<any>): void {
        if (returnForm && returnForm.success) {
            this.router.navigateByUrl('/registerState?key=' + returnForm.message);
        } else {
            this.nzMessageService.error(returnForm.errorMessage)
            this.errorMessage = returnForm.errorMessage;
        }
    }

    confirmationValidator = (control: FormControl): { [s: string]: boolean } => {
        if (!control.value) {
            return {required: true};
        } else if (control.value !== this.validateForm.controls['password'].value) {
            return {confirm: true, error: true};
        }
        return {};
    };

    // generateVerifyCode(event: Event): void {
    //     let tel = this.validateForm.get('tel').value;
    //     this.ssoService.sendCaptcha(tel).subscribe((returnForm) => {
    //         if (returnForm.success) {
    //             this.btnDisable = true;
    //         }
    //     });
    //     event.preventDefault();
    // }

    constructor(private fb: FormBuilder,
                private nzMessageService: NzMessageService,
                private activatedRoute: ActivatedRoute,
                private router: Router,
                private el: ElementRef,
                private renderer2: Renderer2,
                private mainService: MainService) {

        this.titleImageSrc = this.mainService.getTitleImageUrl();

        this.activatedRoute.queryParams.subscribe((params: Params) => {
            const loginFor: string = params['loginFor'];
            if (!loginFor) {
                this._loginFor = null;
            } else {
                this._loginFor = loginFor;
            }
        });
    }

    ngOnInit(): void {
        // this.validateForm = this.fb.group({
        //     email: [null, [Validators.email, Validators.required]],
        //     password: [null, [Validators.required]],
        //     confirmPassword: [null, [Validators.required, this.confirmationValidator]],
        //     loginName: [null, [Validators.required]],
        //     mainUser: [null, [Validators.required]],
        //     // phoneNumberPrefix: ['+86'],
        //     tel: [null, [Validators.required]],
        //     // verifyCode: [null, [Validators.required]],
        //     agree: [null, [Validators.requiredTrue]],
        //     image: [null, [Validators.requiredTrue]],
        // });
    }

    ngAfterViewInit(): void {
        this.updateLoginHeaderPosition();
    }

    @HostListener('window:resize', [])
    updateLoginHeaderPosition() {
        // let registerFormHeight = this.el.nativeElement.querySelector('.register-form').offsetHeight;
        // this.renderer2.setStyle(this.el.nativeElement.querySelector('.login-header'), 'height', `calc(50% - ${registerFormHeight / 2}px)`);
    }
}
