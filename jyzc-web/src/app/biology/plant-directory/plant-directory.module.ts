import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {NzCardModule} from 'ng-zorro-antd/card';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NzIconModule} from 'ng-zorro-antd/icon';
import {BaseGridModule} from '@hy/base/grid';
import {BasePopupModule} from '@hy/base/popup';
import {BaseCardModule} from '@hy/base/card';
import {SysAttachmentUploadAlainModule} from '../../sys-attachment';
import {PlantDirectoryComponent} from './plant-directory/plant-directory.component';

/**
 * 楼盘名录
 */
@NgModule({
    declarations: [PlantDirectoryComponent],
    imports: [
        CommonModule,
        FormsModule,
        BaseGridModule,
        NzCardModule,
        NzButtonModule,
        NzIconModule,
        BasePopupModule,
        BaseCardModule,
        SysAttachmentUploadAlainModule
    ],
    exports: [PlantDirectoryComponent]
})
export class PlantDirectoryModule {
}

/**
 * 楼盘名录菜单页
 */
@NgModule({
    imports: [
        PlantDirectoryModule,
        RouterModule.forChild([{path: '', component: PlantDirectoryComponent}])
    ]
})
export class PlantDirectoryRoutingModule {
}
