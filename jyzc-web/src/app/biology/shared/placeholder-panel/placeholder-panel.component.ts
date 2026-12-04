import {Component, Input, OnInit} from '@angular/core';

@Component({
    selector: 'biology-placeholder-panel',
    templateUrl: './placeholder-panel.component.html',
    styleUrls: ['./placeholder-panel.component.less']
})
export class BiologyPlaceholderPanelComponent implements OnInit {

    @Input() title = '占位面板';

    ngOnInit(): void {
    }
}
