import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule, Routes} from '@angular/router';
import {NzDatePickerModule} from 'ng-zorro-antd/date-picker';
import {NzModalModule} from 'ng-zorro-antd/modal';
import {ScienceEduShellComponent} from './science-edu-shell.component';
import {ScienceEduHomeComponent} from './science-edu-home.component';
import {SciencePromoListComponent} from './science-promo-list.component';
import {SciencePromoDetailComponent} from './science-promo-detail.component';
import {ScienceSpeciesComponent} from './science-species.component';
import {ScienceExamComponent} from './science-exam.component';
import {ScienceEduHeadComponent} from './science-edu-head.component';
import {ScienceEduQrComponent} from './science-edu-qr.component';
import {ScienceKnowledgeComponent} from './science-knowledge.component';
import {ScienceCompanyComponent} from './science-company.component';

const routes: Routes = [
    {
        path: '',
        component: ScienceEduShellComponent,
        data: {breadcrumb: '科普宣传'},
        children: [
            {path: '', component: ScienceEduHomeComponent, data: {breadcrumb: '科普宣传'}},
            {path: 'promo', component: SciencePromoListComponent, data: {title: '宣传', back: 'home', breadcrumb: '宣传'}},
            {path: 'promo/:id', component: SciencePromoDetailComponent, data: {title: '宣传详情', back: 'promo', breadcrumb: '宣传详情'}},
            {path: 'species/:kind', component: ScienceSpeciesComponent, data: {back: 'home', breadcrumb: '科普'}},
            {path: 'exam', component: ScienceExamComponent, data: {title: '答题', back: 'home', breadcrumb: '答题'}},
            {path: 'knowledge', component: ScienceKnowledgeComponent, data: {title: '常用知识', back: 'home', breadcrumb: '常用知识'}},
            {path: 'company', component: ScienceCompanyComponent, data: {title: '公司业务', back: 'home', breadcrumb: '公司业务'}}
        ]
    }
];

@NgModule({
    declarations: [
        ScienceEduShellComponent,
        ScienceEduHomeComponent,
        SciencePromoListComponent,
        SciencePromoDetailComponent,
        ScienceSpeciesComponent,
        ScienceExamComponent,
        ScienceKnowledgeComponent,
        ScienceCompanyComponent,
        ScienceEduHeadComponent,
        ScienceEduQrComponent
    ],
    imports: [
        CommonModule,
        FormsModule,
        NzDatePickerModule,
        NzModalModule,
        RouterModule.forChild(routes)
    ]
})
export class ScienceEduPublicModule {
}
