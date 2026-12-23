import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzInputModule} from 'ng-zorro-antd/input';
import {NzModalModule} from 'ng-zorro-antd/modal';
import {NzRadioModule} from 'ng-zorro-antd/radio';
import {BaseGridModule} from '@hy/base/grid';
import {BaseCardModule} from '@hy/base/card';
import {DyCommentAdminComponent} from './dy-comment-admin.component';

@NgModule({
    declarations: [DyCommentAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        NzInputModule,
        NzModalModule,
        NzRadioModule,
        BaseGridModule,
        BaseCardModule,
        RouterModule.forChild([{path: '', component: DyCommentAdminComponent}])
    ]
})
export class DyCommentAdminModule {
}
