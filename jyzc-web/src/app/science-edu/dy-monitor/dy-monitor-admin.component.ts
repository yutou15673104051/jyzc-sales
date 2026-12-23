import {AfterViewInit, Component, ViewChild} from '@angular/core';
import {SFButton, SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {NzMessageService} from 'ng-zorro-antd/message';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {DyVideo, DyVideoService} from '../dy-video/dy-video.service';
import {DyMonitor, DyMonitorSearch, DyMonitorService} from './dy-monitor.service';

@Component({
    selector: 'dy-monitor-admin',
    templateUrl: './dy-monitor-admin.component.html',
    styleUrls: ['./dy-monitor-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: DyMonitorService
        }
    ]
})
export class DyMonitorAdminComponent implements AfterViewInit {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    keyword = '';
    finding = false;
    candidates: DyVideo[] = [];
    findMessage = '';
    collectionCurl = '';
    importing = false;
    importMessage = '';
    importFailed = false;

    columns: STColumn[] = [
        {title: '加入时间', index: 'addedTimeLabel', width: 150, className: 'text-center word-wrap'},
        {title: '平台', index: 'platformLabel', width: 80, className: 'text-center'},
        {title: '视频标题', index: 'title', width: 260, className: 'text-center word-wrap'},
        {title: '发帖人', index: 'publisherName', width: 140, className: 'text-center word-wrap'},
        {title: '最近刷新', index: 'lastRefreshTimeLabel', width: 150, className: 'text-center word-wrap'},
        {title: '新增评论数', index: 'newCommentCount', width: 110, className: 'text-center'},
        {title: '近3天评论数', index: 'recent3DayCommentCount', width: 120, className: 'text-center'},
        {
            title: '操作',
            width: 140,
            className: 'text-center',
            buttons: [
                {
                    text: '打开',
                    click: (item: DyMonitor) => this.openVideo(item)
                },
                {
                    text: '移除',
                    click: (item: DyMonitor) => this.removeMonitor(item)
                }
            ]
        }
    ];

    schema: SFSchema = {properties: {}};

    searchForm: DyMonitorSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '搜索',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            title: {type: 'string', title: '视频标题', ui: {grid: {span: 8}}},
            platform: {
                type: 'string',
                title: '平台',
                enum: [{label: '抖音', value: 'dy'}, {label: '快手', value: 'ks'}],
                ui: {widget: 'select', allowClear: true, grid: {span: 8}}
            }
        }
    };

    constructor(private monitorService: DyMonitorService,
                private videoService: DyVideoService,
                private nzMessage: NzMessageService) {
    }

    ngAfterViewInit(): void {
        setTimeout(() => {
            const grid = this.grid as (BaseGridComponent & { updateScroll?: () => void }) | undefined;
            grid?.updateScroll?.();
        }, 300);
    }

    importCollection(): void {
        const curl = (this.collectionCurl || '').trim();
        if (!curl) {
            this.importFailed = true;
            this.importMessage = '请先粘贴收藏列表 curl';
            return;
        }
        this.importing = true;
        this.importFailed = false;
        this.importMessage = '';
        this.monitorService.importCollection(curl).subscribe(res => {
            this.importing = false;
            if (res && res.success === false) {
                this.importFailed = true;
                this.importMessage = res.errorMessage || '导入失败';
                return;
            }
            const result = res?.message;
            if (!result) {
                this.importFailed = true;
                this.importMessage = '没有收到导入结果';
                return;
            }
            this.collectionCurl = '';
            this.importMessage = `收藏 ${result.fetched || 0} 条：新加入 ${result.inserted || 0} 条，已在监控池跳过 ${result.skipped || 0} 条`;
            if (result.error) {
                this.importFailed = true;
                this.importMessage = `${this.importMessage}。${result.error}`;
            }
            if (result.inserted) {
                this.grid?.reload();
            }
        }, () => {
            this.importing = false;
            this.importFailed = true;
            this.importMessage = '导入失败';
        });
    }

    findVideos(): void {
        const word = (this.keyword || '').trim();
        if (!word) {
            this.findMessage = '请输入标题或关键词';
            this.candidates = [];
            return;
        }
        this.finding = true;
        this.findMessage = '';
        this.videoService.listWithPage({
            deleteFlag: false,
            keyword: word,
            title: word,
            page: 1,
            rows: 20
        }).subscribe(res => {
            this.finding = false;
            if (res && res.success === false) {
                this.findMessage = res.errorMessage || '查找失败';
                this.candidates = [];
                return;
            }
            this.candidates = res?.message?.rows || [];
            if (!this.candidates.length) {
                this.findMessage = '没有找到视频';
            }
        }, () => {
            this.finding = false;
            this.findMessage = '查找失败';
        });
    }

    addVideo(item: DyVideo): void {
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
            this.grid?.reload();
        }, () => this.nzMessage.error('加入失败'));
    }

    openVideo(item: DyMonitor): void {
        if (item?.videoUrl) {
            window.open(item.videoUrl, '_blank');
        }
    }

    removeMonitor(item: DyMonitor): void {
        const id = item?.id;
        if (!id) {
            return;
        }
        this.monitorService.removeMonitor(id).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '移除失败');
                return;
            }
            this.nzMessage.success('已移出监控池，这条视频的评论已删除');
            this.grid?.reload();
        }, () => this.nzMessage.error('移除失败'));
    }

    wrapSearch(value: DyMonitorSearch): DyMonitorSearch {
        const title = (value?.title || '').trim();
        const platform = (value?.platform || '').trim();
        return {
            deleteFlag: false,
            title: title || undefined,
            platform: platform || undefined
        };
    }
}
