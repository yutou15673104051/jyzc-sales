import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {
    LoadingComponent,
    SingleComponent,
    UnauthorizedComponent
} from "@hy/main/main";
import {LoginGuard } from "@hy/main/core";
import {MainIndexComponent} from "./main/index/main-index.component";
import {MainLoginComponent} from "./main/login";

const routes: Routes = [
    {
        path: 'index', component: MainIndexComponent,
        children: [{
            path: '**',
            canActivate: [LoginGuard],
            component: LoadingComponent
        }]
    },
    {
        path: 'one',
        component: SingleComponent,
        children: [{
            path: '**',
            canActivate: [LoginGuard],
            component: LoadingComponent
        }]
    },
    {path: '', redirectTo: 'index', pathMatch: 'full', canActivate: [LoginGuard]}, // 默认路由(登录)
    {path: 'login', component: MainLoginComponent}, // 默认路由(登录)
    {path: 'unauthorized', component: UnauthorizedComponent},
    {
        path: 'science',
        loadChildren: () => import('./science-edu/public/science-edu-public.module').then(m => m.ScienceEduPublicModule)
    },
    {
        path: '**',
        component: LoadingComponent
    }
];


@NgModule({
    exports: [RouterModule],
    imports: [
        RouterModule.forRoot(routes, {
            useHash: true,
            relativeLinkResolution: 'corrected'
        })
    ],
    entryComponents: [
        LoadingComponent
    ]
})
export class AppRoutingModule {
}
