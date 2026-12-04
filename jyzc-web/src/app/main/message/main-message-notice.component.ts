import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {CommonModule} from '@angular/common';
import {NzCardModule} from "ng-zorro-antd/card";
import {NzTabsModule} from "ng-zorro-antd/tabs";
import {NzListModule} from "ng-zorro-antd/list";
import {NzIconModule} from "ng-zorro-antd/icon";
import {NzPaginationModule} from "ng-zorro-antd/pagination";
import {SimpleMessage} from "src/app/main/message/simple-message";
import {MainMessageService} from "src/app/main/message/main-message.service";
import {NzButtonModule} from "ng-zorro-antd/button";

@Component({
    selector: 'main-message-notice',
    standalone: true,
    imports: [CommonModule, NzCardModule, NzTabsModule, NzListModule, NzIconModule, NzPaginationModule, NzButtonModule],
    template: `
        <ng-template #cc>
            <span nz-icon [nzType]="'info'"></span>
        </ng-template>
        <nz-list nzItemLayout="vertical" *ngIf="messages.length >0">
            <ng-container *ngFor="let message of messages">
                <nz-list-item style="    display: flex;    flex-direction: column;">
                    <div class="ant-notification-notice-content">
                        <div>
                            <div class="ant-notification-notice-message">{{ message.topic }}</div>
                            <div class="ant-notification-notice-description">
                                {{ message.content }}
                            </div>
                        </div>
                    </div>
                    <ul nz-list-item-actions>
                        <nz-list-item-action>
                            {{ message.sendTime }}
                        </nz-list-item-action>
                        <nz-list-item-action>
                            <button nz-button nzSize="small" nzType="primary" (click)="readMessage(message)">设为已读
                            </button>
                        </nz-list-item-action>
                    </ul>
                </nz-list-item>
            </ng-container>
        </nz-list>
        <nz-pagination [(nzPageIndex)]="current" [nzTotal]="total" [nzSize]="'small'"
                       *ngIf="total > 10"></nz-pagination>
        <span *ngIf="total == 0">暂无未处理的消息</span>
    `,
    styles: []
})
export class MainMessageNoticeComponent implements OnInit {


    @Output()
    readFinish = new EventEmitter<any>;

    messages: SimpleMessage[] = [];

    @Input()
    current = 1;

    @Input()
    type;

    total = 0;

    constructor(private mainMessageService: MainMessageService) {
    }

    ngOnInit(): void {
        this.reload();
    }

    readMessage(message: SimpleMessage) {
        this.mainMessageService.readMessage(message.id).subscribe(res => {
            if (res.success) {
                this.reload();
            }
        })
    }

    reload() {
        this.mainMessageService.getByUser({page: this.current, rows: 10, type: this.type})
            .subscribe(res => {
                if (res.success) {
                    this.messages = res.message.rows;
                    this.total = res.message.total;
                    this.readFinish.emit(this.total);
                }
            })
    }
}
