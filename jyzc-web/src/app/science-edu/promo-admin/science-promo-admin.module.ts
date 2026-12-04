import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {BaseGridModule} from '@hy/base/grid';
import {BasePopupModule} from '@hy/base/popup';
import {BaseCardModule} from '@hy/base/card';
import {SciencePromoAdminComponent} from './science-promo-admin.component';

@NgModule({
    declarations: [SciencePromoAdminComponent],
    imports: [
        CommonModule,
        FormsModule,
        NzButtonModule,
        BaseGridModule,
        BasePopupModule,
        BaseCardModule,
        RouterModule.forChild([{path: '', component: SciencePromoAdminComponent}])
    ]
})
export class SciencePromoAdminModule {
}
