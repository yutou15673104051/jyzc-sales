import {
    AfterViewInit,
    Component,
    ElementRef,
    EventEmitter,
    HostListener,
    Input,
    NgZone,
    OnChanges,
    OnDestroy,
    OnInit,
    Output,
    Renderer2,
    SimpleChanges,
    TemplateRef,
    ViewChild
} from '@angular/core';
import {ActivatedRoute, NavigationEnd, Router, RouterLink, RouterLinkActive} from '@angular/router';
import {filter, interval, map, Observable, Subscription, timer} from 'rxjs';
import {CommonModule, PlatformLocation} from '@angular/common';
import {GlobalInterceptor, SessionUser, ShowMenu, ShowMenus, SsoService, TitleService} from '@hy/main/core';
import {ReturnForm, ReturnPage} from '@hy/base/core';
import {NzMessageService} from 'ng-zorro-antd/message';
import {MenuService, OuPasswordModifyModule} from "@hy/main/main";
import {environment} from "src/environments/environment";
import {NzMenuModule} from "ng-zorro-antd/menu";
import {NzIconModule} from "ng-zorro-antd/icon";
import {NzDropDownModule} from "ng-zorro-antd/dropdown";
import {UserModifyModule} from "@hy/main/main/user-modify";
import {NzBadgeModule} from "ng-zorro-antd/badge";
import {MainMessageService} from "../message/main-message.service";
import {HyMessage} from "../../message/entity/hy-message";
import {NzNotificationService} from "ng-zorro-antd/notification";
import {NzButtonModule} from "ng-zorro-antd/button";
import {SimpleMessage} from "../message/simple-message";
import {isScienceEduMenu as matchScienceEduMenu, openScienceEduWindow} from "../../science-edu/science-edu";

@Component({
    selector: 'main-first-menu',
    styleUrls: ['main-first-menu.component.less'],
    templateUrl: './main-first-menu.component.html',
    standalone: true,
    imports: [CommonModule, NzMenuModule, RouterLinkActive, NzIconModule, NzDropDownModule, RouterLink, UserModifyModule, OuPasswordModifyModule, NzBadgeModule,
        NzButtonModule]
})
export class MainFirstMenuComponent implements OnInit, AfterViewInit, OnChanges, OnDestroy {

    /** 可视菜单数量：根据菜单数量自动调整，最少显示全部菜单 */
    visibleCount = 999;
    /** 3 个仍放不下时，改为整行横向滚动 */
    needNativeScroll = false;
    /** 单个菜单项宽度（与 less 中 .ant-menu-item width 保持一致） */
    readonly menuItemWidth = 128;
    /** 菜单项重叠（与 less 中 margin-left: -10px 对应） */
    readonly menuItemOverlap = 10;
    readonly arrowWidth = 28;
    private hostResizeObserver?: ResizeObserver;

    /**
     * 点击顶层菜单
     */
    @Output() topMenuChange = new EventEmitter<ShowMenus | ShowMenu>();

    /**
     * 当前层菜单
     */
    _menus: ShowMenus = [];

    set menus(menus: ShowMenus) {
        this._menus = menus || [];
        this.startIndex = 0;
        this.updateVisibleCount();
    }

    get menus(): ShowMenus {
        return this._menus;
    }

    /** 滑动起始下标 */
    startIndex = 0;

    showBack = true;

    @Input()
    maxWidth: number;

    settingsColor2 = false;

    messagePanel = false;

    record: SessionUser;

    sessionUser: SessionUser;

    showModifyUser = false;

    showModifyPassword = false;

    showModifyList = true;

    messageCount = 0;

    private subscription: Subscription
    private eventSource: EventSource

    index = 0;
    private static staticIndex = 0;

    // depts: OuOrgUser[] = [];

    @ViewChild('notificationTemplate', {static: false}) notificationTemplate: TemplateRef<{}>;

    constructor(
        private location: PlatformLocation,
        private router: Router,
        private elementRef: ElementRef,
        private renderer2: Renderer2,
        private ssoService: SsoService,
        private menuService: MenuService,
        private activatedRoute: ActivatedRoute,
        private nzNotificationService: NzNotificationService,
        private mainMessageService: MainMessageService,
        // private orgUserService: OuOrgUserService,
        protected message: NzMessageService,
        private titleService: TitleService,
        private ngZone: NgZone,
    ) {
        this.index = ++MainFirstMenuComponent.staticIndex;
        const navEnd = this.router.events.pipe(
            filter(evt => evt instanceof NavigationEnd)
        ) as Observable<NavigationEnd>;
        navEnd.subscribe((evt) => {
            this.updateSubTitle(evt.urlAfterRedirects);
            this.update(evt.urlAfterRedirects);
            this.updateVisibleCount(true);
        });
    }

    ngAfterViewInit(): void {
        this.updateVisibleCount();
        if (typeof ResizeObserver !== 'undefined') {
            this.hostResizeObserver = new ResizeObserver(() => {
                this.ngZone.run(() => this.updateVisibleCount());
            });
            this.hostResizeObserver.observe(this.elementRef.nativeElement);
        }
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes['maxWidth']) {
            this.updateVisibleCount();
        }
    }

    @HostListener('window:resize')
    onWindowResize(): void {
        this.updateVisibleCount();
    }

    /** 按剩余宽度决定展示菜单数量，默认显示全部菜单 */
    updateVisibleCount(alignSelected = false): void {
        const host = this.elementRef.nativeElement as HTMLElement;
        if (!host) {
            return;
        }

        const menuCount = this.menus.length;
        if (menuCount === 0) {
            this.visibleCount = 0;
            this.needNativeScroll = false;
            return;
        }

        // 获取容器可用宽度（减去右侧用户信息等空间）
        const hostWidth = host.offsetWidth;
        // 右侧保留空间：用户信息区域大约 200px
        const reservedRight = 200;
        const availableWidth = hostWidth - reservedRight;
        // 初始 padding-left: 10px
        const paddingLeft = 10;
        // 箭头按钮宽度
        const arrowWidth = 28 * 2;
        // 每个菜单项实际占用宽度 = 128 - 10(重叠) = 118px
        const itemWidth = this.menuItemWidth - this.menuItemOverlap;

        // 计算可显示的菜单数量
        let visibleCount = Math.floor((availableWidth - paddingLeft) / itemWidth);

        // 至少显示 3 个菜单
        if (visibleCount < 3) {
            visibleCount = 3;
        }

        // 如果可显示数量小于总菜单数，需要减去箭头占用的宽度，重新计算
        if (visibleCount < menuCount) {
            const contentWidth = itemWidth * visibleCount + arrowWidth + paddingLeft;
            if (contentWidth > availableWidth) {
                visibleCount = Math.floor((availableWidth - arrowWidth - paddingLeft) / itemWidth);
                visibleCount = Math.max(3, visibleCount);
            }
        }

        // 如果计算出的数量 >= 菜单总数，显示全部
        if (visibleCount >= menuCount) {
            this.visibleCount = menuCount;
            this.needNativeScroll = false;
            this.startIndex = 0;
        } else {
            this.visibleCount = visibleCount;
            this.needNativeScroll = false;
        }
    }

    private widthOfCount(count: number, withArrows = true): number {
        const viewport = this.itemTrackWidth(count);
        const arrows = withArrows && this.menus.length > count ? this.arrowWidth * 2 : 0;
        return viewport + arrows;
    }

    private itemTrackWidth(count: number): number {
        const n = Math.max(1, count);
        return this.menuItemStep * (n - 1) + this.menuItemWidth;
    }

    get showArrows(): boolean {
        return !this.needNativeScroll && this.menus.length > this.visibleCount;
    }

    get canSlideLeft(): boolean {
        return this.startIndex > 0;
    }

    get canSlideRight(): boolean {
        return this.startIndex < Math.max(0, this.menus.length - this.visibleCount);
    }

    get menuItemStep(): number {
        return this.menuItemWidth - this.menuItemOverlap;
    }

    get viewportWidth(): number {
        const count = Math.max(1, Math.min(this.visibleCount, this.menus.length || 1));
        return this.itemTrackWidth(count);
    }

    get trackTransform(): string {
        return `translateX(${-this.startIndex * this.menuItemStep}px)`;
    }

    slideLeft(): void {
        if (!this.canSlideLeft) {
            return;
        }
        this.startIndex -= 1;
    }

    slideRight(): void {
        if (!this.canSlideRight) {
            return;
        }
        this.startIndex += 1;
    }

    private scrollSelectedIntoView(): void {
        if (!this.needNativeScroll) {
            return;
        }
        requestAnimationFrame(() => {
            const host = this.elementRef.nativeElement as HTMLElement;
            const selected = host.querySelector('.ant-menu-item-selected') as HTMLElement;
            const viewport = host.querySelector('.menu-scroll-viewport') as HTMLElement;
            if (!selected || !viewport) {
                return;
            }
            const selectedRect = selected.getBoundingClientRect();
            const viewportRect = viewport.getBoundingClientRect();
            if (selectedRect.left < viewportRect.left) {
                viewport.scrollLeft -= viewportRect.left - selectedRect.left;
            } else if (selectedRect.right > viewportRect.right) {
                viewport.scrollLeft += selectedRect.right - viewportRect.right;
            }
        });
    }

    /** 确保当前选中菜单落在可视区域内 */
    ensureSelectedVisible(): void {
        if (this.needNativeScroll) {
            this.startIndex = 0;
            this.scrollSelectedIntoView();
            return;
        }
        if (!this.showArrows) {
            this.startIndex = 0;
            return;
        }
        const selectedIndex = this.findSelectedIndex();
        if (selectedIndex < 0) {
            this.startIndex = Math.min(this.startIndex, this.menus.length - this.visibleCount);
            this.startIndex = Math.max(0, this.startIndex);
            return;
        }
        if (selectedIndex < this.startIndex) {
            this.startIndex = selectedIndex;
        } else if (selectedIndex >= this.startIndex + this.visibleCount) {
            this.startIndex = selectedIndex - this.visibleCount + 1;
        }
    }

    private findSelectedIndex(): number {
        const url = this.router.url;
        return this.menus.findIndex(menu => {
            if (url === menu.routerLink) {
                return true;
            }
            if (menu.code && url.indexOf('/' + menu.code) !== -1) {
                return true;
            }
            if (menu.children) {
                return menu.children.some(child =>
                    url.startsWith(child.routerLink) || (url + '/') === child.routerLink
                );
            }
            return false;
        });
    }

    openMenu(menu: ShowMenu) {
        window.open(window.location.href.replace(window.location.hash, '') + '#/one/' + menu.code + '?showBack=true');
    }

    isForestPatrolMenu(_menu: ShowMenu): boolean {
        return false;
    }

    isScienceEduMenu(menu: ShowMenu): boolean {
        return matchScienceEduMenu(menu);
    }

    openScienceEdu(menu: ShowMenu): void {
        openScienceEduWindow(menu);
    }

    openForestPatrol(): void {
    }

    private updateSubTitle(url) {
        const systemCode = url.split('/')[2];
        this.titleService.subTitle = this.getSubTitle(systemCode, this.activatedRoute.root);
    }

    private getSubTitle(systemCode, route: ActivatedRoute) {
        const children = route.children;
        if (children && children.length > 0) {
            for (let i = 0; i < children.length; i++) {
                const child = children[i];
                if (child.routeConfig.data && child.routeConfig.data['breadcrumb']) {
                    if (child.routeConfig.path === systemCode) {
                        return child.routeConfig.data['breadcrumb'];
                    }
                }
                return this.getSubTitle(systemCode, child);
            }
        }
    }

    private update(url) {
        for (const menu of this.menus) {
            if (url === menu.routerLink) {
                this.topMenuChange.emit(menu);
            } else if (menu.children) {
                for (const menu2 of menu.children) {
                    if (url.startsWith(menu2.routerLink) || (url + '/' === menu2.routerLink)) {
                        this.topMenuChange.emit(menu.children);
                    }
                }
            }
        }
    }

    reloadMessage() {
        this.mainMessageService.getByUser({
            type: 'SYSTEM',
            page: 1,
            rows: 10
        }).subscribe((returnForm: ReturnForm<ReturnPage<HyMessage>>) => {
            if (returnForm.success) {
                this.messageCount = returnForm.message.total;

                if (this.index === MainFirstMenuComponent.staticIndex) {
                    for (let i = 0; i < returnForm.message.rows.length; i++) {
                        this.nzNotificationService.template(this.notificationTemplate!, {
                            nzPlacement: 'bottomRight',
                            nzData: returnForm.message.rows[i]
                        });
                    }
                }
            }
        })
    }

    reloadCountOnly() {
        this.mainMessageService.getByUser({
            type: 'SYSTEM',
            page: 1,
            rows: 10
        }).subscribe((returnForm: ReturnForm<ReturnPage<HyMessage>>) => {
            if (returnForm.success) {
                this.messageCount = returnForm.message.total;
            }
        })
    }

    ngOnInit() {
        this.subscription = timer(3000).subscribe(()=>{
            if (!environment.public) {
                let url = `${environment.baseServerUrl}hy/message/stream?${GlobalInterceptor.globalTokenName}=${window.sessionStorage.getItem('Authorization')}`;
                const eventSource = new EventSource(url);

                this.eventSource = eventSource;

                eventSource.onmessage = (event: MessageEvent) => {
                    let data2 = event.data as string;
                    let data = JSON.parse(data2) as ReturnForm<string>
                    let data3 = JSON.parse(data.message) as SimpleMessage;

                    if (this.index === MainFirstMenuComponent.staticIndex) {
                        this.nzNotificationService.template(this.notificationTemplate!, {
                            nzPlacement: 'bottomRight',
                            nzData: data3
                        });
                    }

                    this.reloadCountOnly();
                }
            } else {
                // todo 暂时仅更新数字
                this.subscription = interval(60000).subscribe(() => {
                    this.reloadCountOnly();
                })
            }
            this.reloadMessage();
        })
        this.menuService.getShowMenu().pipe(
            map((returnForm) => {
                this.showBack = returnForm.message.length > 1;

                let curUrl = this.router.url;
                let noContent = true;
                for (let i = 0; i < returnForm.message.length; i++) {
                    const menu = returnForm.message[i];
                    if (curUrl.indexOf('/' + menu.code) !== -1) {
                        returnForm.message = menu.children;
                        noContent = false;
                        break;
                    }
                }
                if (noContent) {
                    returnForm.message = [];
                }
                let index = 0;
                let count = 0;
                while (count < 3) {
                    index = curUrl.indexOf('/', index) + 1;
                    count++;
                }
                curUrl = curUrl.substring(0, index - 1);
                this.menuService.updateMenus(returnForm.message, curUrl);
                return returnForm;
            })
        ).subscribe((returnForm: ReturnForm<ShowMenus>) => {
            if (returnForm.success) {
                this.menus = returnForm.message;
                this.update(this.router.url);
            }
        });

        const sessionUserStr = window.sessionStorage.getItem('sessionUser');
        if (sessionUserStr) {
            this.sessionUser = JSON.parse(sessionUserStr);
            this.record = this.sessionUser as SessionUser;
        } else {
            this.ssoService
                .getSessionUser()
                .subscribe((returnForm: ReturnForm<SessionUser>) => {
                    if (returnForm.success) {
                        this.sessionUser = JSON.parse(sessionUserStr);
                        this.record = this.sessionUser as SessionUser;
                    }
                });
        }
    }

    backToCas(): void {
        this.menuService.clearCache();
        window.location.href = `http://10.213.13.35:8080/eUrbanMIS/main.htm`;
    }

    // 返回系统
    backToCas2(): void {
        this.menuService.clearCache();
        this.ssoService.logout().subscribe(() => {
            if (environment.qdxc) {
                window.location.href = `http://10.213.13.35:8080/eUrbanMIS/main.htm`;
            } else {
                this.router.navigate(['login']);
            }
        });
    }

    // 退出系统
    signOut(): void {
        this.menuService.clearCache();
        if (environment.qdxc) {
            window.location.href = `${environment.baseServerUrl}sso/logoutWithCas`;
        } else {
            this.ssoService.logout().subscribe(() => {
                if (environment.public) {
                    this.router.navigateByUrl('/login');
                } else {
                    this.router.navigateByUrl('/login');
                }
            });
        }
    }

    // 退出系统
    signOut2(): void {
        this.menuService.clearCache();
        this.ssoService.logout().subscribe(() => {
            this.router.navigateByUrl('/login');
        });
    }

    backToParent() {
        this.router.navigate(['../'], {relativeTo: this.activatedRoute});
    }

    // changeDeptClick(evt: Event) {
    //     this.showModifyList = false;
    //     this.orgUserService.getCurrentUserDepts().subscribe(
    //         res => {
    //             this.depts = [];
    //             if (res.success) {
    //                 this.depts = res.message;
    //             }
    //         }
    //     );
    //     this.settingsColor2 = true;
    //     evt.stopPropagation();
    // }

    changeDept(deptId) {
        if (deptId !== this.sessionUser.mainDeptId) {
            this.ssoService.changeDept(deptId).subscribe(
                res => {
                    if (res.success) {
                        this.message.success('部门切换成功！');
                        this.router.navigateByUrl('/nav');
                    } else {
                        this.message.error('部门切换错误：' + res.errorMessage);
                    }
                }
            );
        }
    }

    visibleChange(value: boolean) {
        if (value) {
            this.showModifyList = true;
        }
    }

    protected readonly environment = environment;

    readMessage(data: SimpleMessage) {
        this.mainMessageService.readMessage(data.id).subscribe(res => {
            if (res.success) {
                this.reloadCountOnly();
            }
        })
    }

    ngOnDestroy(): void {
        this.hostResizeObserver?.disconnect();
        this.hostResizeObserver = undefined;
        if (this.subscription) {
            this.subscription.unsubscribe();
            this.subscription = null;
        }
        if (this.eventSource) {
            this.eventSource.close();
            this.eventSource = null;
        }
    }


}
