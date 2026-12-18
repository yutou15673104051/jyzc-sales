import {Component, OnDestroy, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {Subscription} from 'rxjs';
import {SalesDeal, SalesDealService} from '../deal-admin/sales-deal.service';
import {ScienceEduNav} from './science-edu-nav';

@Component({
    selector: 'science-promo-detail',
    templateUrl: './science-promo-detail.component.html'
})
export class SciencePromoDetailComponent implements OnInit, OnDestroy {

    item: SalesDeal;
    paragraphs: string[] = [];
    coverUrl = '';
    missing = false;
    private sub: Subscription;

    constructor(private route: ActivatedRoute,
                private nav: ScienceEduNav,
                private dealService: SalesDealService) {
    }

    ngOnInit(): void {
        this.sub = this.route.paramMap.subscribe(params => {
            const id = params.get('id');
            this.item = null;
            this.paragraphs = [];
            this.coverUrl = '';
            this.missing = false;
            if (!id) {
                this.missing = true;
                return;
            }
            this.dealService.getPublished(id).subscribe(res => {
                this.item = res?.message;
                this.missing = !this.item;
                this.coverUrl = this.resolveCover(this.item);
                this.paragraphs = (this.item?.content || '')
                    .split(/\n+/)
                    .map(line => line.trim())
                    .filter(line => !!line);
            }, () => this.missing = true);
        });
    }

    ngOnDestroy(): void {
        if (this.sub) {
            this.sub.unsubscribe();
        }
    }

    dateText(value?: string): string {
        return (value || '').replace(/-/g, '.');
    }

    hideCover(): void {
        this.coverUrl = '';
    }

    private resolveCover(item?: SalesDeal): string {
        const id = (item?.coverFile || '').split(',')[0].trim();
        if (!id || id === 'null' || id === 'undefined') {
            return '';
        }
        return this.dealService.getReadAttachmentUrl(id);
    }

    back(): void {
        this.nav.go(['promo']);
    }

    exam(): void {
        this.nav.go(['exam']);
    }
}
