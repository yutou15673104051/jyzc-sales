import {AfterViewInit, Component, ElementRef, HostListener, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ActivatedRoute, NavigationEnd, Router} from '@angular/router';
import {MainService, ShowMenus, SsoService, TitleService} from '@hy/main/core';
import {CommonModule, PlatformLocation} from '@angular/common';
import {filter, interval, Subscription, timer} from "rxjs";
import {NzLayoutModule} from "ng-zorro-antd/layout";
import {MainFirstMenuComponent} from "src/app/main/first-menu";
import {MainMenuComponent} from "src/app/main/menu";

@Component({
    selector: 'main-index',
    templateUrl: './main-index.component.html',
    styleUrls: ['./main-index.component.less'],
    standalone: true,
    imports: [
        CommonModule,
        NzLayoutModule,
        MainFirstMenuComponent,
        MainMenuComponent,
    ],
    styles: [`
        :host {
            text-align: left;
            height: calc(100% - 64px);
        }
    `]
})
export class MainIndexComponent implements OnInit, AfterViewInit, OnDestroy {
    get menuName(): string {
        return this._menuName;
    }

    set menuName(value: string) {
        this._menuName = value;
    }

    public isHome = true;
    private _menuName: string;
    imgUrl = '';

    menu: ShowMenus;

    // 获取到该元素
    @ViewChild('logo', {read: ElementRef, static: true})
    logoDom: ElementRef;

    // 获取到该元素
    @ViewChild('indexHeader', {read: ElementRef, static: true})
    indexHeader: ElementRef;

    remainWidth = 0;

    contentHeight;

    showLogo = true;

    interval: Subscription;
    private routeSubscription: Subscription;
    hash = '';

    constructor(private location: PlatformLocation,
                private router: Router,
                private activatedRoute: ActivatedRoute,
                public titleService: TitleService,
                private mainService: MainService,
                private ssoService: SsoService) {
    }

    // 判断如果是首页,则面包屑不显示
    checkUrl() {
        if (this.location.hash.includes('home')) {
            this.isHome = false;
        } else {
            this.isHome = true;
        }
    }

    ngOnInit() {
        this.imgUrl = this.mainService.getLogoUrl();
        this.checkUrl();
        this.menuName = this.titleService.title;
        this.doCheck();
        timer(0).subscribe(value => {
            this.doCheck();
        });

        this.interval = interval(1000).pipe().subscribe(() => {
            let time = sessionStorage.getItem('EXPIRE_TIME');
            if (time) {
                if (parseInt(time) < new Date().getTime() && document.location.hash.indexOf('popupLogin') === -1) {
                    if (document.location.hash.startsWith('#/login')) {
                        return;
                    }
                    this.router.navigate(['/', {
                        outlets: {popup: 'popupLogin'}
                    }], {
                        relativeTo: this.activatedRoute
                    });
                }
            }
        });
    }

    doCheck() {

        const routeURL: string = '/' + this.activatedRoute.snapshot.url.map(segment => segment.path).join('/') + '/';

        let url = this.router.url.replace(routeURL, '');

        const children = this.activatedRoute.routeConfig && this.activatedRoute.routeConfig.children;
        if (!children) {
            return;
        }
        for (let one of children) {
            if (!one || one.path == null) {
                continue;
            }
            if (!(url.startsWith(one.path + '/') || url === one.path)) {
                continue;
            }
            if (one.data && one.data['breadcrumb']) {
                this.menuName = one.data['breadcrumb'];
                break;
            }
        }
    }


    ngAfterViewInit(): void {
        this.hash = this.router.url;
        this.updateRemainWidth();
        this.routeSubscription = this.router.events.pipe(
            filter(event => event instanceof NavigationEnd) // 过滤出NavigationEnd事件
        ).subscribe((event: NavigationEnd) => {
            this.hash = event.urlAfterRedirects;
            this.updateRemainWidth();
        });
    }


    @HostListener('window:resize', [])
    updateRemainWidth() {
        this.remainWidth = window.innerWidth - this.logoDom.nativeElement.offsetWidth - 25;
        // this.contentHeight = `${window.innerHeight - this.indexHeader.nativeElement.offsetHeight}px`;
        setTimeout(() => {
            if (this.hash.indexOf('dtyy/ewdt') > -1 || this.hash.indexOf('dtyy/ai') > -1 || this.hash.indexOf('dtyy/device') > -1) {
                this.contentHeight = `calc(100vh - 75px)`;
                // this.contentHeight = `${window.innerHeight - 74}px`;
                document.querySelector('.ant-layout-content .content').setAttribute('class', 'content top-26');
                document.querySelector('body').setAttribute('style', 'overflow-y: hidden');
            } else {
                this.contentHeight = `calc(100vh - 75px)`;
                // this.contentHeight = `${window.innerHeight - 100}px`;
                document.querySelector('.ant-layout-content .content').setAttribute('class', 'content');
                document.querySelector('body').setAttribute('style', '');
            }
        }, 5);
    }

    get showBreadcrumb() {
        return window.innerWidth > 600;
    }

    topMenuChange(menu: any) {
        this.menu = menu;
    }

    ngOnDestroy(): void {
        if (this.interval) {
            this.interval.unsubscribe();
            this.interval = null;
        }
        if (this.routeSubscription) {
            this.routeSubscription.unsubscribe();
            this.routeSubscription = null;
        }
    }
}
