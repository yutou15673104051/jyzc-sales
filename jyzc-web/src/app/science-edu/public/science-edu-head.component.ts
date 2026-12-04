import {Component, EventEmitter, Input, Output} from '@angular/core';
import {ScienceEduNav} from './science-edu-nav';

@Component({
    selector: 'science-edu-head',
    templateUrl: './science-edu-head.component.html'
})
export class ScienceEduHeadComponent {

    @Input() title = '';
    @Input() backLabel = '返回首页';
    @Output() back = new EventEmitter<void>();

    constructor(private nav: ScienceEduNav) {
    }

    home(): void {
        this.nav.home();
    }
}
