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
import {AnimalDirectoryComponent} from './animal-directory/animal-directory.component';

/**
 * 人员名录
 */
@NgModule({
    declarations: [AnimalDirectoryComponent],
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
    exports: [AnimalDirectoryComponent]
})
export class AnimalDirectoryModule {
}

/**
 * 人员名录菜单页
 */
@NgModule({
    imports: [
        AnimalDirectoryModule,
        RouterModule.forChild([{path: '', component: AnimalDirectoryComponent}])
    ]
})
export class AnimalDirectoryRoutingModule {
}
