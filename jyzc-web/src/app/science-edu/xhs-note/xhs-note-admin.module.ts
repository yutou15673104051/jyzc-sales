import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzInputModule} from 'ng-zorro-antd/input';
import {BaseGridModule} from '@hy/base/grid';
import {BaseCardModule} from '@hy/base/card';
import {XhsNoteAdminComponent} from './xhs-note-admin.component';

@NgModule({
    declarations: [XhsNoteAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        NzInputModule,
        BaseGridModule,
        BaseCardModule,
        RouterModule.forChild([{path: '', component: XhsNoteAdminComponent}])
    ]
})
export class XhsNoteAdminModule {
}
