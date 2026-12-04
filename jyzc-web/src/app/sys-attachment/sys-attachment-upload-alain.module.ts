import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {SysAttachmentUploadAlainComponent} from './sys-attachment-upload-alain.component';
import {DelonFormModule, WidgetRegistry} from '@delon/form';
import {FormsModule} from '@angular/forms';
import {NzUploadModule} from "ng-zorro-antd/upload";
import {NzIconModule} from "ng-zorro-antd/icon";
import {NzButtonModule} from "ng-zorro-antd/button";
import {NzGridModule} from 'ng-zorro-antd/grid';
import { NzProgressModule } from 'ng-zorro-antd/progress';
import {NzModalModule} from 'ng-zorro-antd/modal';


@NgModule({
    declarations: [SysAttachmentUploadAlainComponent],
    imports: [
        CommonModule,
        DelonFormModule,
        FormsModule,
        NzUploadModule,
        NzIconModule,
        NzButtonModule,
        NzGridModule,
        NzProgressModule,
        NzModalModule
    ],
    exports: [SysAttachmentUploadAlainComponent],
    entryComponents: [SysAttachmentUploadAlainComponent]
})
export class SysAttachmentUploadAlainModule {
    constructor(widgetRegistry: WidgetRegistry) {
        widgetRegistry.register(SysAttachmentUploadAlainComponent.KEY, SysAttachmentUploadAlainComponent);
    }
}
