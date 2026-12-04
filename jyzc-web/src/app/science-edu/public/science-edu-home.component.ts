import {Component, OnDestroy, OnInit} from '@angular/core';
import {interval, Subscription} from 'rxjs';
import {ScienceEduNav} from './science-edu-nav';
import {ScienceHomeSummary, ScienceSpeciesService} from './science-species.service';

@Component({
    selector: 'science-edu-home',
    templateUrl: './science-edu-home.component.html'
})
export class ScienceEduHomeComponent implements OnInit, OnDestroy {

    summary: ScienceHomeSummary = {};
    clock = '';
    hotKey = '';
    hintLabel = '';
    hintTip = '';
    private clockSub: Subscription;

    constructor(private nav: ScienceEduNav,
                private speciesService: ScienceSpeciesService) {
    }

    ngOnInit(): void {
        this.tick();
        this.clockSub = interval(20000).subscribe(() => this.tick());
        this.speciesService.summary().subscribe(res => {
            this.summary = res?.message || {};
        });
    }

    ngOnDestroy(): void {
        if (this.clockSub) {
            this.clockSub.unsubscribe();
        }
    }

    open(path: string[]): void {
        this.nav.go(path);
    }

    hot(key: string): void {
        this.hotKey = key;
        if (key === 'promo') {
            this.hintLabel = '宣传';
            this.hintTip = `${this.summary.dealCount || 0} 笔已成交业务`;
        } else if (key === 'plant') {
            this.hintLabel = '楼盘名录';
            this.hintTip = `${this.summary.estateCount || 0} 个楼盘`;
        } else if (key === 'animal') {
            this.hintLabel = '人员名录';
            this.hintTip = `${this.summary.staffCount || 0} 位同事`;
        } else {
            const total = this.summary.questionCount || 0;
            const draw = total >= 10 ? 10 : total;
            this.hintLabel = '答题';
            this.hintTip = `${draw} 道练习题`;
        }
    }

    cool(): void {
        this.hotKey = '';
    }

    private tick(): void {
        const now = new Date();
        const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
        this.clock = `${now.getMonth() + 1} 月 ${now.getDate()} 日 ${weeks[now.getDay()]}　${this.pad(now.getHours())}:${this.pad(now.getMinutes())}`;
    }

    private pad(value: number): string {
        return value < 10 ? '0' + value : String(value);
    }
}
