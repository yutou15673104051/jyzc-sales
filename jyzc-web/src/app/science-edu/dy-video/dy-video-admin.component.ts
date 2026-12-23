import {AfterViewInit, Component, ViewChild} from '@angular/core';
import {SFButton, SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzModalService} from 'ng-zorro-antd/modal';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {DyVideo, DyVideoSearch, DyVideoService} from './dy-video.service';
import {DyMonitorService} from '../dy-monitor/dy-monitor.service';

const VIDEO_STATUSES = ['未联系', '联系中', '已联系', '已加微信', '已到访', '已成交', '已失效'];

@Component({
    selector: 'dy-video-admin',
    templateUrl: './dy-video-admin.component.html',
    styleUrls: ['./dy-video-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: DyVideoService
        }
    ]
})
export class DyVideoAdminComponent implements AfterViewInit {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    curl = '';
    sampleKeyword = '';
    importing = false;
    batching = false;
    selectedCount = 0;
    message = '';
    failed = false;

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '发布时间', index: 'publishTimeLabel', width: 150, className: 'text-center word-wrap'},
        {title: '标题', index: 'title', width: 370, className: 'text-center word-wrap'},
        {title: '关键词', index: 'keyword', width: 100, className: 'text-center word-wrap'},
        {title: '发帖人名称', index: 'publisherName', width: 140, className: 'text-center word-wrap'},
        {title: 'IP属地', index: 'publisherLocation', width: 100, className: 'text-center word-wrap'},
        {title: '状态', index: 'status', width: 90, className: 'text-center word-wrap'},
        {
            title: '操作',
            width: 260,
            className: 'text-center',
            buttons: [
                {
                    text: '打开',
                    click: (item: DyVideo) => this.openVideo(item)
                },
                {
                    text: '加入监控',
                    click: (item: DyVideo) => this.watchVideo(item)
                },
                {
                    text: '变更状态',
                    children: VIDEO_STATUSES.map(status => ({
                        text: status,
                        iif: (item: DyVideo) => item.status !== status,
                        click: (item: DyVideo) => this.changeStatus(item, status)
                    }))
                },
                {
                    text: '移除',
                    click: (item: DyVideo) => this.removeVideo(item)
                }
            ]
        },
        {title: '抓取时间', index: 'fetchTimeLabel', width: 150, className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: DyVideoSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '搜索',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            word: {type: 'string', title: '关键词或标题', ui: {grid: {span: 8}}},
            publisherLocation: {type: 'string', title: 'IP属地', ui: {grid: {span: 8}}},
            status: {
                type: 'string',
                title: '状态',
                enum: VIDEO_STATUSES.map(item => ({label: item, value: item})),
                ui: {widget: 'select', allowClear: true, grid: {span: 8}}
            }
        }
    };

    constructor(private videoService: DyVideoService,
                private monitorService: DyMonitorService,
                private nzMessage: NzMessageService,
                private modal: NzModalService) {
    }

    ngAfterViewInit(): void {
        setTimeout(() => {
            const grid = this.grid as (BaseGridComponent & { updateScroll?: () => void }) | undefined;
            grid?.updateScroll?.();
        }, 300);
    }

    onCheckboxChange = (event: { checkbox?: DyVideo[] }): void => {
        this.selectedCount = event?.checkbox?.length || 0;
    };

    afterGridReload(): void {
        this.selectedCount = 0;
    }

    batchWatch(): void {
        const ids = this.selectedIds();
        if (!ids.length) {
            this.nzMessage.warning('请先勾选视频');
            return;
        }
        this.batching = true;
        this.monitorService.batchAdd(ids).subscribe(res => {
            this.batching = false;
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '加入失败');
                return;
            }
            const inserted = Number(res?.message?.inserted || 0);
            const skipped = Number(res?.message?.skipped || 0);
            if (inserted && skipped) {
                this.nzMessage.success(`已加入 ${inserted} 条，已在监控池跳过 ${skipped} 条`);
            } else if (inserted) {
                this.nzMessage.success(`已加入监控池 ${inserted} 条`);
            } else {
                this.nzMessage.success('选中的视频都已在监控池');
            }
            this.clearChecked();
            this.grid?.reload();
        }, () => {
            this.batching = false;
            this.nzMessage.error('加入失败');
        });
    }

    confirmBatchRemove(): void {
        const ids = this.selectedIds();
        if (!ids.length) {
            this.nzMessage.warning('请先勾选视频');
            return;
        }
        this.modal.confirm({
            nzTitle: '提示',
            nzContent: `确定移除选中的 ${ids.length} 条视频？`,
            nzOkText: '确认',
            nzCancelText: '取消',
            nzOnOk: () => new Promise<void>((resolve, reject) => {
                this.batching = true;
                this.videoService.removeVideos(ids).subscribe(res => {
                    this.batching = false;
                    if (res && res.success === false) {
                        this.nzMessage.error(res.errorMessage || '移除失败');
                        reject();
                        return;
                    }
                    this.nzMessage.success(`已移除 ${ids.length} 条`);
                    this.clearChecked();
                    this.grid?.reload();
                    resolve();
                }, () => {
                    this.batching = false;
                    this.nzMessage.error('移除失败');
                    reject();
                });
            })
        });
    }

    private selectedIds(): string[] {
        const rows = (this.grid?.checkData || []) as DyVideo[];
        return rows.map(item => item?.id).filter((id): id is string => !!id);
    }

    private clearChecked(): void {
        this.selectedCount = 0;
        if (this.grid) {
            this.grid.checkData = [];
        }
    }

    changeStatus(item: DyVideo, status: string): void {
        const id = item?.id;
        if (!id || !status || item.status === status) {
            return;
        }
        this.videoService.changeStatus(id, status).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '状态更新失败');
                return;
            }
            item.status = status;
            this.grid?.st?.setRow(item, {status});
            this.nzMessage.success('状态已更新');
        }, () => this.nzMessage.error('状态更新失败'));
    }

    watchVideo(item: DyVideo): void {
        const id = item?.id;
        if (!id) {
            return;
        }
        this.monitorService.add(id).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '加入失败');
                return;
            }
            this.nzMessage.success('已加入监控池');
        }, () => this.nzMessage.error('加入失败'));
    }

    openVideo(item: DyVideo): void {
        if (item?.videoUrl) {
            window.open(item.videoUrl, '_blank');
        }
    }

    removeVideo(item: DyVideo): void {
        const id = item?.id;
        if (!id) {
            return;
        }
        this.videoService.removeVideo(id).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '移除失败');
                return;
            }
            this.grid?.reload();
        }, () => this.nzMessage.error('移除失败'));
    }

    wrapSearch(value: DyVideoSearch): DyVideoSearch {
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
        this.videoService.importCurl(curl, keyword).subscribe(res => {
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
