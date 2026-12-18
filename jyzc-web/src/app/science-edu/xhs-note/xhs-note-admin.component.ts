import {AfterViewInit, Component, ViewChild} from '@angular/core';
import {SFButton, SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {NzMessageService} from 'ng-zorro-antd/message';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {XhsNote, XhsNoteSearch, XhsNoteService} from './xhs-note.service';

const NOTE_STATUSES = ['未联系', '联系中', '已联系', '已加微信', '已到访', '已成交', '已失效'];

@Component({
    selector: 'xhs-note-admin',
    templateUrl: './xhs-note-admin.component.html',
    styleUrls: ['./xhs-note-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: XhsNoteService
        }
    ]
})
export class XhsNoteAdminComponent implements AfterViewInit {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    curl = '';
    sampleKeyword = '';
    importing = false;
    message = '';
    failed = false;

    columns: STColumn[] = [
        {title: '发布时间', index: 'publishTimeLabel', width: 150, className: 'text-center word-wrap'},
        {title: '时间原文', index: 'publishTimeText', width: 100, className: 'text-center word-wrap'},
        {title: '标题', index: 'title', width: 220, className: 'text-center word-wrap'},
        {title: '关键词', index: 'keyword', width: 100, className: 'text-center word-wrap'},
        {title: '发帖人名称', index: 'publisherName', width: 140, className: 'text-center word-wrap'},
        {title: '状态', index: 'status', width: 90, className: 'text-center word-wrap'},
        {
            title: '操作',
            width: 200,
            className: 'text-center',
            buttons: [
                {
                    text: '打开',
                    click: (item: XhsNote) => this.openNote(item)
                },
                {
                    text: '变更状态',
                    children: NOTE_STATUSES.map(status => ({
                        text: status,
                        iif: (item: XhsNote) => item.status !== status,
                        click: (item: XhsNote) => this.changeStatus(item, status)
                    }))
                },
                {
                    text: '移除',
                    click: (item: XhsNote) => this.removeNote(item)
                }
            ]
        },
        {title: '抓取时间', index: 'fetchTimeLabel', width: 150, className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: XhsNoteSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '搜索',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            word: {type: 'string', title: '关键词或标题', ui: {grid: {span: 8}}},
            publisherLocation: {type: 'string', title: '位置', ui: {grid: {span: 8}}},
            status: {
                type: 'string',
                title: '状态',
                enum: NOTE_STATUSES.map(item => ({label: item, value: item})),
                ui: {widget: 'select', allowClear: true, grid: {span: 8}}
            }
        }
    };

    constructor(private noteService: XhsNoteService,
                private nzMessage: NzMessageService) {
    }

    ngAfterViewInit(): void {
        setTimeout(() => {
            const grid = this.grid as (BaseGridComponent & { updateScroll?: () => void }) | undefined;
            grid?.updateScroll?.();
        }, 300);
    }

    changeStatus(item: XhsNote, status: string): void {
        const id = item?.id;
        if (!id || !status || item.status === status) {
            return;
        }
        this.noteService.changeStatus(id, status).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '状态更新失败');
                return;
            }
            item.status = status;
            this.grid?.st?.setRow(item, {status});
            this.nzMessage.success('状态已更新');
        }, () => this.nzMessage.error('状态更新失败'));
    }

    openNote(item: XhsNote): void {
        if (item?.noteUrl) {
            window.open(item.noteUrl, '_blank');
        }
    }

    removeNote(item: XhsNote): void {
        const id = item?.id;
        if (!id) {
            return;
        }
        this.noteService.removeNote(id).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '移除失败');
                return;
            }
            this.grid?.reload();
        }, () => this.nzMessage.error('移除失败'));
    }

    wrapSearch(value: XhsNoteSearch): XhsNoteSearch {
        const word = (value?.word || '').trim();
        const location = (value?.publisherLocation || '').trim();
        const status = (value?.status || '').trim();
        return {
            deleteFlag: false,
            word: word || undefined,
            keyword: word || undefined,
            title: word || undefined,
            publisherLocation: location || undefined,
            status: status || undefined
        };
    }

    search(): void {
        const curl = (this.curl || '').trim();
        const keyword = (this.sampleKeyword || '').trim();
        if (!curl) {
            this.failed = true;
            this.message = '请先粘贴 curl';
            return;
        }
        if (!keyword) {
            this.failed = true;
            this.message = '请粘贴一个关键字';
            return;
        }
        this.importing = true;
        this.failed = false;
        this.message = '';
        this.noteService.importCurl(curl, keyword).subscribe(res => {
            this.importing = false;
            if (res && res.success === false) {
                this.failed = true;
                this.message = res.errorMessage || '没有收到导入结果';
                return;
            }
            const result = res?.message;
            if (!result) {
                this.failed = true;
                this.message = '没有收到导入结果';
                return;
            }
            const words = result.keywords || result.keyword || keyword;
            this.message = `按 ${keyword.length} 个字请求了「${words}」：新增 ${result.inserted || 0} 条，已存在跳过 ${result.skipped || 0} 条，智能筛选去掉 ${result.filtered || 0} 条`;
            if (result.error) {
                this.failed = true;
                this.message = result.keywords ? `${this.message}。${result.error}` : result.error;
            }
            if (result.inserted || result.skipped || result.keywords) {
                this.grid?.reload();
            }
        }, () => {
            this.importing = false;
            this.failed = true;
            this.message = '请求失败';
        });
    }
}
