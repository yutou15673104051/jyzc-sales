import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzInputModule} from 'ng-zorro-antd/input';
import {BaseGridModule} from '@hy/base/grid';
import {BaseCardModule} from '@hy/base/card';
import {DyMonitorAdminComponent} from './dy-monitor-admin.component';

@NgModule({
    declarations: [DyMonitorAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        NzInputModule,
        BaseGridModule,
        BaseCardModule,
        RouterModule.forChild([{path: '', component: DyMonitorAdminComponent}])
    ]
})
export class DyMonitorAdminModule {
}
