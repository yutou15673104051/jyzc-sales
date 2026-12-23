import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzInputModule} from 'ng-zorro-antd/input';
import {NzModalModule} from 'ng-zorro-antd/modal';
import {BaseGridModule} from '@hy/base/grid';
import {BaseCardModule} from '@hy/base/card';
import {DyVideoAdminComponent} from './dy-video-admin.component';

@NgModule({
    declarations: [DyVideoAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        NzInputModule,
        NzModalModule,
        BaseGridModule,
        BaseCardModule,
        RouterModule.forChild([{path: '', component: DyVideoAdminComponent}])
    ]
})
export class DyVideoAdminModule {
}
