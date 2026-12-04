import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {HyMessageComponent} from './hy-message/hy-message.component';


const routes: Routes = [
    {
        path: '', component: HyMessageComponent
    }
];


@NgModule({
    exports: [
        RouterModule
    ],
    imports: [
        RouterModule.forChild(routes)
    ]
})
export class HyMessageRoutingModule {
}
