import {AfterViewInit, Component, ElementRef, HostListener, OnInit, Renderer2} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterLinkWithHref} from '@angular/router';
import {
    DevicePixelRatioService,
    LazyLoaderCacheService,
    LoginUser,
    MainService,
    SessionUser,
    SsoService
} from '@hy/main/core';
import {GlobalConfig, ReturnForm} from '@hy/base/core';
import {NzMessageService} from 'ng-zorro-antd/message';
import {timer} from "rxjs";
import {MenuService} from "@hy/main/main";
import {CommonModule} from "@angular/common";
import {NzFormModule} from "ng-zorro-antd/form";
import {NzInputModule} from "ng-zorro-antd/input";
import {NzButtonModule} from "ng-zorro-antd/button";
import {environment} from "src/environments/environment";
import { NzIconModule } from 'ng-zorro-antd/icon';
@Component({
    selector: 'hy-login',
    templateUrl: './main-login.component.html',
    styleUrls: ['./main-login.component.less'],
    standalone: true,
    imports: [
        CommonModule,
        ReactiveFormsModule,
        NzFormModule,
        NzInputModule,
        NzButtonModule,
        RouterLinkWithHref,
        NzIconModule,
    ]
})
export class MainLoginComponent implements OnInit, AfterViewInit {

    widthScale = 1;

    heightScale = 1;
    passwordVisible = false;
    /**
     * 错误消息
     */
    errorMessage = '';

    /**
     * 验证码url
     */
    verifyCodeSrc;

    /**
     * 系统标题
     */
    titleImageSrc;

    showTitleImage = true;

    /**
     * 系统背景
     */
    backgroundImageSrc;

    readonly = true;

    /**
     * 登录对象
     */
    login: LoginUser = {
        // userName: 'yutou',
        // password: '1234567',
        userName: '',
        password: '',
        orgId: '',
        verifyCodeKey: null,
        verifyCode: null
    };

    _loginFor: string;

    systemLogin: boolean;

    resetKey = '';
    resetPassword = '';
    resetText = '当前密码已过期，';

    validateForm: FormGroup;

    resetPasswordForm: FormGroup;
    registerForm: FormGroup;
    isRegister = false;

    get adminQueryParam() {
        if (this._loginFor) {
            return {system: true, loginFor: this._loginFor};
        } else {
            return {system: true};
        }
    }

    get normalQueryParam() {
        if (this._loginFor) {
            return {loginFor: this._loginFor};
        } else {
            return {};
        }
    }

    submitForm(): void {
        for (const i in this.validateForm.controls) {
            this.validateForm.controls[i].markAsDirty();
            this.validateForm.controls[i].updateValueAndValidity();
        }
    }

    constructor(private fb: FormBuilder,
                public ssoService: SsoService,
                private activatedRoute: ActivatedRoute,
                private router: Router,
                private el: ElementRef,
                private renderer2: Renderer2,
                private menuService: MenuService,
                private message: NzMessageService,
                private devicePixelRatioService: DevicePixelRatioService,
                private lazyLoaderService: LazyLoaderCacheService,
                private globalConfig: GlobalConfig,
                private mainService: MainService,
    ) {
        this.titleImageSrc = this.mainService.getTitleImageUrl();
        this.backgroundImageSrc = this.mainService.getBackgroundImageUrl();
    }

    ngOnInit(): void {

        let params = this.activatedRoute.snapshot.queryParams;
        const loginFor: string = params['loginFor'];
        if (!loginFor) {
            this._loginFor = null;
        } else {
            this._loginFor = decodeURIComponent(loginFor);
        }

        this.systemLogin = params['system'] === 'true';

        const o = {
            password: [null, [Validators.required]],
            rememberMe: [null]
        };

        if (this.globalConfig.production) {
            o['verifyCode'] = [null, [Validators.pattern(/^[0-9]{4}$/)]];
        }

        if (!this.systemLogin) {
            o['userName'] = [null, [Validators.required]];
        }

        this.validateForm = this.fb.group(o);

        this.validateForm.statusChanges.subscribe((value) => {
            this.errorMessage = null;
        });

        this.resetPasswordForm = this.fb.group({
            password: [null, [Validators.required]],
        });


        // 检查是否在登录状态，进行跳转
        this.ssoService.checkLogin().subscribe(v => {
            if (v.success) {
                this.doRedirect();
            } else {

                this.ssoService.reloadPublicKey();
                this.refreshVerifyCode();

                this.devicePixelRatioService.init();
            }
        });
    }

    ngAfterViewInit(): void {
        this.refreshVerifyCode();
        this.getScale();
    }

    doLogin() {
        if (this.validateForm.valid) {
            this.ssoService.login(this.login, this.systemLogin).subscribe((returnForm: ReturnForm<SessionUser>) => {
                if (returnForm.success) {
                    this.doRedirect();
                } else {
                    if (returnForm.status === -6) {
                        const temp = returnForm.errorMessage.split('~');
                        this.resetKey = temp[0];
                        this.resetText = temp[1];
                        this.resetPassword = '';
                    } else {
                        this.resetKey = '';
                        this.errorMessage = returnForm.errorMessage;
                    }
                    this.refreshVerifyCode();
                }
            });
        }
    }

    doResetPassword() {
        if (this.resetPassword && this.resetKey) {
            this.ssoService.resetPasswordByKey(this.resetKey, this.resetPassword).subscribe((returnForm: ReturnForm<SessionUser>) => {
                if (returnForm.success) {
                    this.resetKey = null;
                    this.refreshVerifyCode();
                } else {
                    this.resetText = returnForm.errorMessage;
                }
            });
        } else {
            this.message.info('请输入密码');
        }
    }

    refreshVerifyCode() {
        this.ssoService.getVerifyCode(this.login.verifyCodeKey).subscribe({
            next: (returnForm) => {
                if (returnForm.success) {
                    this.login.verifyCodeKey = returnForm.message.verifyCodeKey;
                    this.verifyCodeSrc = 'data:image/jpg;base64,' + returnForm.message.verifyCodeSrc;
                }
            },
            error: (error) => {
                console.error(error);
            }
        });
    }

    forgotPassword() {
        this.message.info('请联系管理员重置密码！');
    }

    private doRedirect() {
        if (this._loginFor && !this._loginFor.startsWith('/login')) {
            const index = this._loginFor.indexOf('?');
            let url;
            if (index > -1) {
                url = this._loginFor.substr(0, index);
            } else {
                url = this._loginFor;
            }
            url = url.replace('(popup:popupLogin)', '');
            const queryParam = {};
            if (index >= 0) {
                const o = this._loginFor.substr(index + 1);
                for (const a of o.split('&')) {
                    const temp = a.split('=');
                    queryParam[temp[0]] = temp[1];
                }
            }
            this.router.navigate([url], {
                queryParams: queryParam
            });
        } else {
            this.router.navigate(['/index/']);
        }
    }

    focus() {
        timer(100).subscribe(() => {
            this.readonly = false;
        });
    }

    @HostListener('window:resize', [])
    getScale() {
        const screenWidth = document.body.clientWidth;
        this.widthScale = screenWidth / 1920;
        const screenHeight = document.body.clientHeight;
        this.heightScale = screenHeight / 1080;
    }
    toRegister() {
        this.isRegister=true
    }
    protected readonly environment = environment;
}
