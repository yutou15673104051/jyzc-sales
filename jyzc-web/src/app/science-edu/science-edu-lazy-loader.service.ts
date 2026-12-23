import {Injectable, Type} from '@angular/core';
import {Observable} from 'rxjs';
import {Routes} from '@angular/router';
import {LazyLoaderCacheService} from '@hy/main/core';
import {DY_COMMENT_LAZY_KEY, DY_MONITOR_LAZY_KEY, DY_VIDEO_LAZY_KEY, SALES_DEAL_LAZY_KEY, SCIENCE_EDU_LAZY_KEY, SCIENCE_EDU_PROMO_LAZY_KEY, SCIENCE_EDU_QUESTION_LAZY_KEY, XHS_NOTE_LAZY_KEY} from './science-edu';

/**
 * 科普宣传模块懒加载。菜单 loadChildren 填下面三个编码。
 */
@Injectable({
    providedIn: 'root'
})
export class ScienceEduLazyLoaderService {

    constructor(private lazyLoaderService: LazyLoaderCacheService) {
        this.register(SCIENCE_EDU_LAZY_KEY, () =>
            import('./public/science-edu-public.module').then(m => m.ScienceEduPublicModule)
        );
        this.register(SCIENCE_EDU_PROMO_LAZY_KEY, () =>
            import('./promo-admin/science-promo-admin.module').then(m => m.SciencePromoAdminModule)
        );
        this.register(SCIENCE_EDU_QUESTION_LAZY_KEY, () =>
            import('./question-admin/science-question-admin.module').then(m => m.ScienceQuestionAdminModule)
        );
        this.register(SALES_DEAL_LAZY_KEY, () =>
            import('./deal-admin/sales-deal-admin.module').then(m => m.SalesDealAdminModule)
        );
        this.register(XHS_NOTE_LAZY_KEY, () =>
            import('./xhs-note/xhs-note-admin.module').then(m => m.XhsNoteAdminModule)
        );
        this.register(DY_VIDEO_LAZY_KEY, () =>
            import('./dy-video/dy-video-admin.module').then(m => m.DyVideoAdminModule)
        );
        this.register(DY_MONITOR_LAZY_KEY, () =>
            import('./dy-monitor/dy-monitor-admin.module').then(m => m.DyMonitorAdminModule)
        );
        this.register(DY_COMMENT_LAZY_KEY, () =>
            import('./dy-comment/dy-comment-admin.module').then(m => m.DyCommentAdminModule)
        );
    }

    private register(key: string, loader: () => Promise<Type<any>>) {
        this.lazyLoaderService.register(
            key,
            new Observable<Type<any> | Routes>(subscriber => {
                loader().then(moduleType => {
                    subscriber.next(moduleType);
                    subscriber.complete();
                });
            })
        );
    }
}
