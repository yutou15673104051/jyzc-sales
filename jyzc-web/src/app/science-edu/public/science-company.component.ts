import {Component, OnInit} from '@angular/core';
import {SalesMaterial, ScienceCompanyService} from './science-company.service';
import {ScienceEduNav} from './science-edu-nav';

interface CompanyGroup {
    category: string;
    lead: string;
    items: SalesMaterial[];
}

const CATEGORIES = ['公司定位', '处置方案', '线下渠道', '线上渠道', '契税', '个税与费用', '交易流程'];

@Component({
    selector: 'science-company',
    templateUrl: './science-company.component.html'
})
export class ScienceCompanyComponent implements OnInit {

    groups: CompanyGroup[] = [];
    loading = false;
    failed = false;

    constructor(private nav: ScienceEduNav,
                private companyService: ScienceCompanyService) {
    }

    ngOnInit(): void {
        this.loading = true;
        this.companyService.listPublished().subscribe(res => {
            this.loading = false;
            const rows = res?.message || [];
            this.groups = CATEGORIES.map(category => this.group(category, rows)).filter(group => group.items.length || group.lead);
            this.failed = !this.groups.length;
        }, () => {
            this.loading = false;
            this.failed = true;
        });
    }

    home(): void {
        this.nav.home();
    }

    private group(category: string, rows: SalesMaterial[]): CompanyGroup {
        const matched = rows.filter(item => item.category === category);
        const note = matched.find(item => item.highlight === '说明');
        return {
            category,
            lead: note?.content || '',
            items: note ? matched.filter(item => item !== note) : matched
        };
    }
}
