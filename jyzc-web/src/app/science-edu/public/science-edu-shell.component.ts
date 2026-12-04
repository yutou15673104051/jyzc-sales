import {Component, OnDestroy, OnInit, ViewEncapsulation} from '@angular/core';
import {NavigationEnd, NavigationStart, Router} from '@angular/router';
import {Subscription} from 'rxjs';
import {isScienceEduPublicUrl, SCIENCE_EDU_PUBLIC_PATH, openScienceEduWindow} from '../science-edu';
import {ScienceEduNav} from './science-edu-nav';
import {ScienceEduUi} from './science-edu-ui.service';

@Component({
    selector: 'science-edu-shell',
    templateUrl: './science-edu-shell.component.html',
    styleUrls: ['./science-edu.less'],
    encapsulation: ViewEncapsulation.None,
    providers: [ScienceEduNav, ScienceEduUi]
})
export class ScienceEduShellComponent implements OnInit, OnDestroy {

    /** 从菜单点进来时走独立窗口，窗口内才渲染科普页面 */
    standalone = false;

    /** 最近一次还在科普模块里的地址，滑动返回滑出模块时用它回到上一层 */
    private currentUrl = SCIENCE_EDU_PUBLIC_PATH;
    private correcting = false;
    private heldUntil = 0;
    private syncTimer: ReturnType<typeof setTimeout>;
    private sub: Subscription;

    constructor(public ui: ScienceEduUi, private router: Router, private nav: ScienceEduNav) {
        const path = this.router.url.split('?')[0];
        this.standalone = isScienceEduPublicUrl(path) || path.indexOf('/one/') === 0;
        if (isScienceEduPublicUrl(ScienceEduShellComponent.primary(this.router.url))) {
            this.currentUrl = ScienceEduShellComponent.withoutOutlet(this.router.url);
        }
    }

    ngOnInit(): void {
        if (!this.standalone) {
            openScienceEduWindow();
            return;
        }
        this.sub = this.router.events.subscribe(event => {
            if (event instanceof NavigationEnd) {
                this.remember(event.urlAfterRedirects);
                return;
            }
            if (event instanceof NavigationStart) {
                this.onBrowserMove(event);
            }
        });
        window.addEventListener('popstate', this.scheduleSync);
        window.addEventListener('hashchange', this.scheduleSync);
    }

    ngOnDestroy(): void {
        if (this.sub) {
            this.sub.unsubscribe();
        }
        clearTimeout(this.syncTimer);
        window.removeEventListener('popstate', this.scheduleSync);
        window.removeEventListener('hashchange', this.scheduleSync);
    }

    /**
     * 手机左右滑是浏览器历史返回，不是页面上的返回按钮。
     * 安卓上这次返回经常滑出 #/science，或地址变了视图没跟上。
     */
    private onBrowserMove(event: NavigationStart): void {
        if (this.correcting || !this.isHistoryMove(event)) {
            return;
        }
        if (this.hold()) {
            this.replace(this.currentUrl);
            return;
        }
        if (!this.isSafe(event.url)) {
            this.replace(this.backTarget(this.currentUrl));
        }
    }

    private scheduleSync = (): void => {
        clearTimeout(this.syncTimer);
        this.syncTimer = setTimeout(() => this.syncFromBrowser(), 50);
    };

    private syncFromBrowser(): void {
        if (this.correcting) {
            return;
        }
        const hashUrl = this.hashUrl();
        if (!this.same(hashUrl, this.currentUrl) && this.hold()) {
            this.replace(this.currentUrl);
            return;
        }
        if (!this.isSafe(hashUrl)) {
            this.replace(this.backTarget(this.currentUrl));
            return;
        }
        if (!this.same(this.router.url, hashUrl)) {
            this.replace(hashUrl);
        }
    }

    private hold(): boolean {
        if (!this.nav.holdBrowserBack) {
            return false;
        }
        const now = Date.now();
        if (now < this.heldUntil) {
            return true;
        }
        const held = this.nav.holdBrowserBack();
        if (held) {
            this.heldUntil = now + 800;
        }
        return held;
    }

    private replace(url: string): void {
        const next = url || SCIENCE_EDU_PUBLIC_PATH;
        if (this.same(this.router.url, next) && this.same(this.hashUrl(), next)) {
            return;
        }
        this.correcting = true;
        this.router.navigateByUrl(next, {replaceUrl: true}).finally(() => {
            this.correcting = false;
        });
    }

    private remember(url: string): void {
        const primary = ScienceEduShellComponent.primary(url);
        if (isScienceEduPublicUrl(primary)) {
            this.currentUrl = ScienceEduShellComponent.withoutOutlet(url);
        }
    }

    private backTarget(from: string): string {
        const path = ScienceEduShellComponent.primary(from);
        if (/^\/science\/promo\/.+/.test(path)) {
            return '/science/promo';
        }
        return SCIENCE_EDU_PUBLIC_PATH;
    }

    /** 还在科普公开页，且没有登录弹层这类附加出口 */
    private isSafe(url: string): boolean {
        if (!url || url.indexOf('(') >= 0) {
            return false;
        }
        return isScienceEduPublicUrl(ScienceEduShellComponent.primary(url));
    }

    private isHistoryMove(event: NavigationStart): boolean {
        return event.navigationTrigger === 'popstate' || event.navigationTrigger === 'hashchange';
    }

    private hashUrl(): string {
        const raw = (window.location.hash || '').replace(/^#/, '');
        return raw || '/';
    }

    private same(left: string, right: string): boolean {
        return ScienceEduShellComponent.withoutOutlet(left || '') === ScienceEduShellComponent.withoutOutlet(right || '');
    }

    private static primary(url: string): string {
        return ScienceEduShellComponent.withoutOutlet(url).split('?')[0];
    }

    private static withoutOutlet(url: string): string {
        return (url || '').split('(')[0];
    }

    open(): void {
        openScienceEduWindow();
    }
}
