import {Component, OnInit} from '@angular/core';
import {NzConfigService} from 'ng-zorro-antd/core/config';
import {NzMessageService} from "ng-zorro-antd/message";
import {GlobalInterceptor} from "@hy/main/core";
import {BASE_MAP_PROVIDER_SERVICE} from "@hy/base-map";
import {OlMapProviderService} from "@hy/base-map-ol";

@Component({
    selector: 'hy-root',
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.less'],
    providers: [
        {
            provide: BASE_MAP_PROVIDER_SERVICE,
            useClass: OlMapProviderService,
            multi: true
        }
    ]
})
export class AppComponent implements OnInit {

    constructor(private nzConfigService: NzConfigService,
                private globalInterceptor: GlobalInterceptor,
                private nzMessageService: NzMessageService) {
    }

    ngOnInit() {
    }

}
