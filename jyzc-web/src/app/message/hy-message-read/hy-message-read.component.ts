import {Component, Input, OnInit} from '@angular/core';
import {Observable} from 'rxjs';
import {HyMessageRead} from '../entity/hy-message-read';
import {HyMessageReadSearchForm} from '../entity/hy-message-read-search-form';
import {BaseService, ReturnForm} from "@hy/base/core";
import {HyMessageService} from "../service/hy-message.service";
import {STColumn} from "@delon/abc/st";
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
    selector: 'hy-message-read',
    templateUrl: './hy-message-read.component.html',
    styleUrls: ['./hy-message-read.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: HyMessageService
        }
    ]
})
export class HyMessageReadComponent implements OnInit {

    columns: STColumn[] = [
        {
            title: '接收人',
            index: 'userName',
            width: 100,
            className: 'text-center word-wrap'
        }, {
            title: '接收时间',
            index: 'readTime',
            width: 140,
            className: 'text-center word-wrap'
        }
    ];

    searchForm: HyMessageReadSearchForm;

    @Input()
    messageId?: string;

    constructor(
        private message: NzMessageService,
        private hyMessageService: HyMessageService) {
    }

    ngOnInit(): void {
        this.searchForm = {
            messageId: this.messageId
        };
    }

    customLoadMethod(page: HyMessageReadSearchForm): Observable<ReturnForm<HyMessageRead[]>> {
        return this.hyMessageService.getReceiveUserRead(page.messageId);
    }
}
