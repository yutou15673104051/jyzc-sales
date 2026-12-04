import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzCardModule} from 'ng-zorro-antd/card';
import {BaseGridModule} from '@hy/base/grid';
import {BasePopupModule} from '@hy/base/popup';
import {BaseCardModule} from '@hy/base/card';
import {SysAttachmentUploadAlainModule} from '../../sys-attachment';
import {ScienceQuestionAdminComponent} from './science-question-admin.component';

@NgModule({
    declarations: [ScienceQuestionAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        BaseGridModule,
        NzCardModule,
        BasePopupModule,
        BaseCardModule,
        SysAttachmentUploadAlainModule,
        RouterModule.forChild([{path: '', component: ScienceQuestionAdminComponent}])
    ]
})
export class ScienceQuestionAdminModule {
}
