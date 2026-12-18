import {Component, OnDestroy, OnInit} from '@angular/core';
import {ScienceEduNav} from './science-edu-nav';
import {SalesDeal, SalesDealService} from '../deal-admin/sales-deal.service';

@Component({
    selector: 'science-promo-list',
    templateUrl: './science-promo-list.component.html'
})
export class SciencePromoListComponent implements OnInit, OnDestroy {

    keyword = '';
    appliedKeyword = '';
    dateRange: Date[] | null = null;
    page = 1;
    pageSize = 6;
    loading = false;
    all: SalesDeal[] = [];
    private keywordTimer: ReturnType<typeof setTimeout>;
    private brokenCovers = new Set<string>();

    constructor(private nav: ScienceEduNav,
                private dealService: SalesDealService) {
    }

    ngOnInit(): void {
        this.load();
    }

    ngOnDestroy(): void {
        clearTimeout(this.keywordTimer);
    }

    get filtered(): SalesDeal[] {
        const start = this.rangeDay(0);
        const end = this.rangeDay(1);
        return this.all.filter(item => {
            const title = `${item.title || ''} ${item.estateName || ''}`;
            if (this.appliedKeyword && title.indexOf(this.appliedKeyword) < 0) {
                return false;
            }
            if (start && (item.dealDate || '') < start) {
                return false;
            }
            if (end && (item.dealDate || '') > end) {
                return false;
            }
            return true;
        });
    }

    get pageRows(): SalesDeal[] {
        const safePage = Math.min(this.page, this.pageCount);
        const begin = (safePage - 1) * this.pageSize;
        return this.filtered.slice(begin, begin + this.pageSize);
    }

    get pageCount(): number {
        return Math.max(1, Math.ceil(this.filtered.length / this.pageSize));
    }

    get pageNumbers(): number[] {
        return Array.from({length: this.pageCount}, (_, index) => index + 1);
    }

    onKeyword(): void {
        clearTimeout(this.keywordTimer);
        this.keywordTimer = setTimeout(() => this.search(), 300);
    }

    onDate(): void {
        this.page = 1;
    }

    search(): void {
        this.appliedKeyword = (this.keyword || '').trim();
        this.page = 1;
    }

    reset(): void {
        this.keyword = '';
        this.appliedKeyword = '';
        this.dateRange = null;
        this.page = 1;
    }

    go(page: number): void {
        if (page < 1 || page > this.pageCount) {
            return;
        }
        this.page = page;
    }

    home(): void {
        this.nav.home();
    }

    open(item: SalesDeal): void {
        if (item.id) {
            this.nav.go(['promo', item.id]);
        }
    }

    countMode(mode: string): number {
        return this.all.filter(item => item.bizMode === mode).length;
    }

    get totalWan(): string {
        let sum = 0;
        for (const item of this.all) {
            const matched = /^([\d.]+)万$/.exec((item.dealPrice || '').trim());
            if (!matched) {
                return '';
            }
            sum += Number(matched[1]);
        }
        if (!this.all.length) {
            return '';
        }
        const rounded = Math.round(sum * 10) / 10;
        return `${rounded}万`;
    }

    summary(item: SalesDeal): string {
        return [item.bizMode, item.dealDate ? this.dateText(item.dealDate) : ''].filter(text => !!text).join(' · ');
    }

    dateText(value?: string): string {
        return (value || '').replace(/-/g, '.');
    }

    coverUrl(item: SalesDeal): string {
        const id = this.coverId(item);
        if (!id || this.brokenCovers.has(id)) {
            return '';
        }
        return this.dealService.getReadAttachmentUrl(id);
    }

    markCoverBroken(item: SalesDeal): void {
        const id = this.coverId(item);
        if (id) {
            this.brokenCovers.add(id);
        }
    }

    private coverId(item: SalesDeal): string {
        const id = (item?.coverFile || '').split(',')[0].trim();
        if (!id || id === 'null' || id === 'undefined') {
            return '';
        }
        return id;
    }

    private rangeDay(index: number): string {
        const value = this.dateRange && this.dateRange[index];
        if (!(value instanceof Date) || Number.isNaN(value.getTime())) {
            return '';
        }
        const month = `${value.getMonth() + 1}`.padStart(2, '0');
        const day = `${value.getDate()}`.padStart(2, '0');
        return `${value.getFullYear()}-${month}-${day}`;
    }

    private load(): void {
        this.loading = true;
        this.dealService.listPublished().subscribe(res => {
            this.loading = false;
            this.all = (res?.message || []).slice();
        }, () => {
            this.loading = false;
            this.all = [];
        });
    }
}
