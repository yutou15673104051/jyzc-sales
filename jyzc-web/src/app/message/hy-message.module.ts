import {NgModule} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {NzCardModule} from "ng-zorro-antd/card";
import {NzButtonModule} from "ng-zorro-antd/button";
import {NzIconModule} from "ng-zorro-antd/icon";
import {BaseGridModule} from "@hy/base/grid";
import {OuOrgUserTreeSelectAlainModule} from "@hy/ou/ou-org-user-tree-select-alain";
import {BasePopupModule} from "@hy/base/popup";
import {HyMessageRoutingModule} from "./hy-message-routing.module";
import {HyMessageComponent} from "./hy-message/hy-message.component";
import {HyMessageReadComponent} from "./hy-message-read/hy-message-read.component";
import {BaseCardModule} from "@hy/base/card";


@NgModule({
    imports: [
        CommonModule,
        HyMessageRoutingModule,
        FormsModule,
        BaseGridModule,
        NzCardModule,
        NzButtonModule,
        NzIconModule,
        OuOrgUserTreeSelectAlainModule,
        BasePopupModule,
        BaseCardModule
    ],
    declarations: [
        HyMessageComponent,
        HyMessageReadComponent
    ]
})
export class HyMessageModule {
}
