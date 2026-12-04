import {Injectable} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';

/**
 * 在科普宣传壳子里跳转。服务挂在壳组件上，相对路径从壳路由算。
 */
@Injectable()
export class ScienceEduNav {

    /**
     * 浏览器后退时由子页面接住。返回 true 表示留在当前页（例如答题中要先确认）。
     */
    holdBrowserBack: (() => boolean) | null = null;

    constructor(private router: Router, private route: ActivatedRoute) {
    }

    go(commands: any[]): void {
        this.router.navigate(commands, {relativeTo: this.route});
    }

    home(): void {
        this.go(['./']);
    }
}
