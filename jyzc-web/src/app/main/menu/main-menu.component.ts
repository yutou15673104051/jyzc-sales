import {Component, Input, OnChanges, OnInit, ViewChild} from '@angular/core';
import {ShowMenu, ShowMenus} from '@hy/main/core';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {CommonModule} from "@angular/common";
import {NzLayoutModule} from "ng-zorro-antd/layout";
import {NzMenuModule} from "ng-zorro-antd/menu";
import {isScienceEduMenu as matchScienceEduMenu, openScienceEduWindow} from "../../science-edu/science-edu";

@Component({
    selector: 'main-menu',
    templateUrl: './main-menu.component.html',
    styleUrls: ['./main-menu.component.less'],
    standalone: true,
    imports: [CommonModule, NzLayoutModule, NzMenuModule, RouterLinkActive, RouterLink, RouterOutlet]
})
export class MainMenuComponent implements OnInit, OnChanges {

    @ViewChild('ccc', {static: true}) ccc: any;

    _menu: ShowMenus;

    activeRouter = '';

    @Input() height;

    showSecond = false;

    @Input()
    set menu(menu: ShowMenus) {
        if (!menu) {
            return;
        }
        this.showSecond = Array.isArray(menu);
        this._menu = menu;
    }

    get menu() {
        return this._menu;
    }

    constructor(private router: Router) {
    }

    ngOnInit() {
    }

    ngOnChanges() {
        this.activeRouter = this.router.url;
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

    openScienceEdu(menu: ShowMenu, event?: Event): void {
        event?.preventDefault();
        event?.stopPropagation();
        openScienceEduWindow(menu);
    }

    openForestPatrol(event?: Event): void {
        event?.preventDefault();
        event?.stopPropagation();
    }

}
