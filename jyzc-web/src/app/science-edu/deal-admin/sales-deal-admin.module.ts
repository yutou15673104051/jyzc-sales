import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterModule} from '@angular/router';
import {BaseGridModule} from '@hy/base/grid';
import {BasePopupModule} from '@hy/base/popup';
import {BaseCardModule} from '@hy/base/card';
import {SysAttachmentUploadAlainModule} from '../../sys-attachment';
import {SalesDealAdminComponent} from './sales-deal-admin.component';

@NgModule({
    declarations: [SalesDealAdminComponent],
    imports: [
        CommonModule,
        BaseGridModule,
        BasePopupModule,
        BaseCardModule,
        SysAttachmentUploadAlainModule,
        RouterModule.forChild([{path: '', component: SalesDealAdminComponent}])
    ]
})
export class SalesDealAdminModule {
}
