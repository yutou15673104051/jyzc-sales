import {NgModule} from '@angular/core';
import {AppComponent} from "./app.component";
import {environment} from "../environments/environment";
import {MainModule, OuPasswordModifyModule} from "@hy/main/main";
import {HTTP_INTERCEPTORS} from "@angular/common/http";
import {JsonInterceptor} from "@hy/main/core";
import {I18nApiInterceptor} from "./core/i18n-api.interceptor";
import {AppRoutingModule} from "./app-routing.module";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {NzButtonModule} from "ng-zorro-antd/button";
import {SysLazyLoaderService} from "@hy/sys/loader";
import {RmLazyLoaderService} from "@hy/rm/loader";
import {OuLazyLoaderService} from "@hy/ou/loader";
import {UpLazyLoaderService} from "@hy/up/loader";
import {MainIndexComponent} from "./main/index/main-index.component";
import {NzLayoutModule} from "ng-zorro-antd/layout";
import {CommonModule} from '@angular/common';
import {MainMenuComponent} from "./main/menu";
import {MainLoginComponent} from "./main/login";
import {NzMenuModule} from "ng-zorro-antd/menu";
import {NzFormModule} from "ng-zorro-antd/form";
import {NzInputModule} from "ng-zorro-antd/input";
import {MainFirstMenuComponent} from "src/app/main/first-menu";
import {NzDropDownModule} from "ng-zorro-antd/dropdown";
import {NzIconModule} from "ng-zorro-antd/icon";
import {UserModifyModule} from "@hy/main/main/user-modify";
import {BiologyLazyLoaderService} from "./biology/biology-lazy-loader.service";
import {ScienceEduLazyLoaderService} from "./science-edu/science-edu-lazy-loader.service";
import {HyMessageLazyLoaderService} from "./message/hy-message-lazy-loader.service";
import {zh_CN as nz_zh_CN} from "ng-zorro-antd/i18n";
import {zh_CN as delon_zh_CN, ALAIN_I18N_TOKEN} from "@delon/theme";
import {
    BASE_URL_INJECTION_TOKEN,
    GlobalConfig,
} from "@hy/base/core";
import {BASE_I18N_INJECTION_TOKEN, BaseI18nLanguage, I18nSfService} from "@hy/base/i18n";


@NgModule({
    declarations: [AppComponent],
    imports: [
        CommonModule,
        MainModule,
        AppRoutingModule,
        FormsModule,
        NzButtonModule,
        NzLayoutModule,
        NzMenuModule,
        ReactiveFormsModule,
        NzFormModule,
        NzInputModule,
        NzDropDownModule,
        NzIconModule,
        UserModifyModule,
        OuPasswordModifyModule,
        MainIndexComponent,
        MainLoginComponent,
        MainMenuComponent,
        MainFirstMenuComponent,
    ],
    providers: [
        {
            provide: ALAIN_I18N_TOKEN,
            useClass: I18nSfService,
            multi: false
        },
        {
            provide: BASE_I18N_INJECTION_TOKEN,
            useValue: {
                language: 'zh-CN',
                text: '中文',
                nzLocale: nz_zh_CN,
                delonLocale: delon_zh_CN,
                order: 0,
            } as BaseI18nLanguage,
            multi: true
        },
        {
            provide: BASE_URL_INJECTION_TOKEN,
            useValue: environment.baseServerUrl
        },
        {
            provide: GlobalConfig,
            useValue: {
                baseServerUrl: environment.baseServerUrl,
                production: environment.production
            } as GlobalConfig
        },
        environment.production ? {
            provide: HTTP_INTERCEPTORS,
            useClass: JsonInterceptor,
            multi: true
        } : [],
        {
            provide: HTTP_INTERCEPTORS,
            useClass: I18nApiInterceptor,
            multi: true
        },
    ],
    bootstrap: [AppComponent]
})
export class AppModule {

    constructor(private ouLazyLoaderService: OuLazyLoaderService,
                private rmLazyLoaderService: RmLazyLoaderService,
                private sysLazyLoaderService: SysLazyLoaderService,
                private upLazyLoaderService: UpLazyLoaderService,
                private biologyLazyLoaderService: BiologyLazyLoaderService,
                private scienceEduLazyLoaderService: ScienceEduLazyLoaderService,
                private hyMessageLazyLoaderService: HyMessageLazyLoaderService
    ) {

    }
}
