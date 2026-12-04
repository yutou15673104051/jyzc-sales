import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {CommonModule} from '@angular/common';
import {NzCardModule} from "ng-zorro-antd/card";
import {NzTabsModule} from "ng-zorro-antd/tabs";
import {NzListModule} from "ng-zorro-antd/list";
import {NzIconModule} from "ng-zorro-antd/icon";
import {NzPaginationModule} from "ng-zorro-antd/pagination";
import {MainMessageNoticeComponent} from "./main-message-notice.component";
import {NzBadgeModule} from "ng-zorro-antd/badge";

@Component({
    selector: 'main-message',
    standalone: true,
    imports: [CommonModule, NzCardModule, NzTabsModule, NzListModule, NzIconModule, NzPaginationModule, MainMessageNoticeComponent, NzBadgeModule],
    template: `
        <nz-tabset [nzTabPosition]="'top'">
            <nz-tab [nzTitle]="titleTemplate" >
                <ng-template #titleTemplate>
                    <nz-badge [nzCount]="systemCount" [nzOverflowCount]="99" [nzOffset]="[15, -5]">
                        <span>系统消息</span>
                    </nz-badge>
                </ng-template>
                <ng-template nz-tab>
                    <main-message-notice (readFinish)="readFinishEvent($event,'SYSTEM')" [type]="'SYSTEM'"></main-message-notice>
                </ng-template>
            </nz-tab>
            <nz-tab [nzTitle]="titleTemplate1">
                <ng-template #titleTemplate1>
                    <nz-badge [nzCount]="workFlowCount" [nzOverflowCount]="99" [nzOffset]="[15, -5]">
                        <span>流程提醒</span>
                    </nz-badge>
                </ng-template>
                <ng-template nz-tab>
                    <main-message-notice (readFinish)="readFinishEvent($event,'WORKFLOW')" [type]="'WORKFLOW'"></main-message-notice>
                </ng-template>
            </nz-tab>
        </nz-tabset>
    `,
    styles: []
})
export class MainMessageComponent implements OnInit {


    @Output()
    readFinish = new EventEmitter<any>;


    @Input()
    current = 1;

    systemCount = 0;
    workFlowCount = 0;

    constructor() {
    }

    ngOnInit(): void {
    }


    readFinishEvent(e, type){
        if(type === 'SYSTEM'){
            this.systemCount = e;
        } else if(type === 'WORKFLOW'){
            this.workFlowCount = e;
        }
        this.readFinish.emit(true);
    }

}
