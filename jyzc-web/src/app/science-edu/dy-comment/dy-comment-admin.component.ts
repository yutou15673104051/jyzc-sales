import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SFButton, SFSchema} from '@delon/form';
import {STColumn} from '@delon/abc/st';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzModalService} from 'ng-zorro-antd/modal';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {DyComment, DyCommentSearch, DyCommentService} from './dy-comment.service';

const COMMENT_STATUSES = ['未读', '已读', '已联系'];
const AUTO_REFRESH_MS = 5 * 60 * 1000;

@Component({
    selector: 'dy-comment-admin',
    templateUrl: './dy-comment-admin.component.html',
    styleUrls: ['./dy-comment-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: DyCommentService
        }
    ]
})
export class DyCommentAdminComponent implements OnInit, AfterViewInit, OnDestroy {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    curl = '';
    saving = false;
    refreshing = false;
    curlSaved = false;
    dySaved = false;
    ksSaved = false;
    dyAwemeId = '';
    ksAwemeId = '';
    dySaveTimeLabel = '';
    ksSaveTimeLabel = '';
    message = '';
    failed = false;
    todayCount = 0;
    lastExecuteLabel = '';
    totalInserted = 0;
    unreadCount = 0;
    selectedCount = 0;
    progressVisible = false;
    successVisible = false;
    successMessage = '';
    refreshDone = 0;
    refreshTotal = 0;
    refreshPercent = 0;
    private autoTimer?: ReturnType<typeof setTimeout>;
    private progressTimer?: ReturnType<typeof setInterval>;
    private successTimer?: ReturnType<typeof setTimeout>;
    autoRefreshOn = false;
    private background = false;

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: 40},
        {title: '平台', index: 'platformLabel', width: 80, className: 'text-center'},
        {title: '评论时间', index: 'commentTimeLabel', width: 150, className: 'text-center word-wrap'},
        {title: '评论内容', index: 'content', width: 300, className: 'text-center word-wrap'},
        {title: '评论人昵称', index: 'nickname', width: 100, className: 'text-center word-wrap'},
        {title: 'IP属地', index: 'ipLocation', width: 90, className: 'text-center word-wrap'},
        {
            title: '状态',
            index: 'status',
            width: 80,
            className: 'text-center word-wrap',
            safeType: 'safeHtml',
            format: (item: DyComment) => item.status === '未读'
                ? '<span style="color:#cf1322">未读</span>'
                : (item.status || '')
        },
        {title: '视频标题', index: 'videoTitle', width: 200, className: 'text-center word-wrap'},
        {
            title: '操作',
            width: 180,
            className: 'text-center',
            buttons: [
                {
                    text: '打开视频',
                    click: (item: DyComment) => this.openVideo(item)
                },
                {
                    text: '变更状态',
                    children: COMMENT_STATUSES.map(status => ({
                        text: status,
                        iif: (item: DyComment) => item.status !== status,
                        click: (item: DyComment) => this.changeStatus(item, status)
                    }))
                }
            ]
        }
    ];

    schema: SFSchema = {properties: {}};

    searchForm: DyCommentSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '搜索',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            word: {type: 'string', title: '内容、昵称或标题', ui: {grid: {span: 8}}},
            platform: {
                type: 'string',
                title: '平台',
                enum: [{label: '抖音', value: 'dy'}, {label: '快手', value: 'ks'}],
                ui: {widget: 'select', allowClear: true, grid: {span: 8}}
            },
            ipLocation: {type: 'string', title: 'IP属地', ui: {grid: {span: 8}}},
            status: {
                type: 'string',
                title: '状态',
                enum: COMMENT_STATUSES.map(item => ({label: item, value: item})),
                ui: {widget: 'select', allowClear: true, grid: {span: 8}}
            }
        }
    };

    constructor(private commentService: DyCommentService,
                private nzMessage: NzMessageService,
                private modal: NzModalService) {
    }

    ngOnInit(): void {
        this.loadCurlInfo();
        this.loadRefreshStat();
        this.loadUnread();
    }

    onAutoRefreshChange(): void {
        if (this.autoRefreshOn) {
            this.scheduleAuto();
            return;
        }
        this.clearAuto();
    }

    onCheckboxChange = (event: { checkbox?: DyComment[] }): void => {
        this.selectedCount = event?.checkbox?.length || 0;
    };

    loadUnread(): void {
        this.commentService.unreadCount().subscribe(res => {
            if (res && res.success === false) {
                return;
            }
            this.unreadCount = Number(res?.message || 0);
        });
    }

    afterGridReload(): void {
        this.selectedCount = 0;
        this.loadUnread();
    }

    confirmRead(): void {
        const ids = this.selectedIds();
        if (!ids.length) {
            this.nzMessage.warning('请先勾选评论');
            return;
        }
        this.commentService.markRead(ids).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '标为已读失败');
                return;
            }
            this.nzMessage.success('已标为已读');
            this.clearChecked();
            this.grid?.reload();
            this.loadUnread();
        }, () => this.nzMessage.error('标为已读失败'));
    }

    ngOnDestroy(): void {
        this.clearAuto();
        this.stopProgressPoll();
        this.clearSuccessTimer();
    }

    ngAfterViewInit(): void {
        setTimeout(() => {
            const grid = this.grid as (BaseGridComponent & { updateScroll?: () => void }) | undefined;
            grid?.updateScroll?.();
        }, 300);
    }

    loadRefreshStat(): void {
        this.commentService.refreshStat().subscribe(res => {
            this.applyStat(res?.message);
        });
    }

    loadCurlInfo(): void {
        this.commentService.curlInfo().subscribe(res => {
            this.applyCurlInfo(res?.message);
        });
    }

    private applyCurlInfo(info?: { saved?: boolean; dySaved?: boolean; ksSaved?: boolean; dyAwemeId?: string; ksAwemeId?: string; dySaveTimeLabel?: string; ksSaveTimeLabel?: string; awemeId?: string; saveTimeLabel?: string }): void {
        this.dySaved = !!info?.dySaved;
        this.ksSaved = !!info?.ksSaved;
        this.dyAwemeId = info?.dyAwemeId || '';
        this.ksAwemeId = info?.ksAwemeId || '';
        this.dySaveTimeLabel = info?.dySaveTimeLabel || '';
        this.ksSaveTimeLabel = info?.ksSaveTimeLabel || '';
        this.curlSaved = !!(info?.saved || this.dySaved || this.ksSaved);
        if (!this.dySaved && !this.ksSaved && info?.saved) {
            this.dySaved = true;
            this.dyAwemeId = info.awemeId || '';
            this.dySaveTimeLabel = info.saveTimeLabel || '';
        }
    }

    save(): void {
        const curl = (this.curl || '').trim();
        if (!curl) {
            this.failed = true;
            this.message = '请先粘贴评论接口 curl';
            return;
        }
        this.saving = true;
        this.failed = false;
        this.message = '';
        this.commentService.saveCurl(curl).subscribe(res => {
            this.saving = false;
            if (res && res.success === false) {
                this.failed = true;
                this.message = res.errorMessage || '保存失败';
                return;
            }
            const info = res?.message;
            this.applyCurlInfo(info);
            this.failed = false;
            const platformName = info?.platform === 'ks' ? '快手' : '抖音';
            this.message = `已保存${platformName}评论 curl，视频 id 是 ${info?.awemeId || ''}`;
            this.curl = '';
        }, () => {
            this.saving = false;
            this.failed = true;
            this.message = '保存失败';
        });
    }

    refresh(): void {
        const curl = (this.curl || '').trim();
        if (curl) {
            this.refreshing = true;
            this.failed = false;
            this.message = '';
            this.commentService.saveCurl(curl).subscribe(res => {
                if (res && res.success === false) {
                    this.refreshing = false;
                    this.failRefresh(res.errorMessage || '保存失败');
                    return;
                }
                this.applyCurlInfo(res?.message);
                this.curl = '';
                this.doRefresh();
            }, () => {
                this.refreshing = false;
                this.failRefresh('保存失败');
            });
            return;
        }
        if (!this.curlSaved) {
            this.failed = true;
            this.message = '请先粘贴并保存评论接口 curl';
            return;
        }
        this.refreshing = true;
        this.failed = false;
        this.message = '';
        this.doRefresh();
    }

    private doRefresh(): void {
        this.startProgress();
        this.commentService.refresh().subscribe(res => {
            this.refreshing = false;
            if (res && res.success === false) {
                this.finishProgress();
                this.failRefresh(res.errorMessage || '刷新失败');
                return;
            }
            const result = res?.message;
            if (!result) {
                this.finishProgress();
                this.failRefresh('没有收到刷新结果');
                return;
            }
            this.applyStat(result);
            const text = `监控池 ${result.videoCount || 0} 条视频：新增 ${result.inserted || 0} 条，已有跳过 ${result.skipped || 0} 条`;
            this.message = text;
            if (result.cancelled) {
                this.finishProgress();
                this.failed = false;
                this.message = `已停止拉取：新增 ${result.inserted || 0} 条，已有跳过 ${result.skipped || 0} 条`;
                if (result.error) {
                    this.message = `${this.message}。${result.error}`;
                }
                this.scheduleAuto();
                this.loadUnread();
                if (result.inserted) {
                    this.grid?.reload();
                }
                return;
            }
            if (result.error) {
                this.finishProgress();
                this.failRefresh(result.error);
                this.message = `${this.message}。${result.error}`;
                return;
            }
            this.failed = false;
            this.scheduleAuto();
            this.loadUnread();
            if (result.inserted) {
                this.grid?.reload();
            }
            this.showSuccess(text);
        }, () => {
            this.refreshing = false;
            this.finishProgress();
            this.failRefresh('刷新失败');
        });
    }

    private startProgress(): void {
        this.closeSuccess();
        this.background = false;
        this.refreshDone = 0;
        this.refreshTotal = 0;
        this.refreshPercent = 0;
        this.progressVisible = true;
        this.stopProgressPoll();
        this.pollProgress();
        this.progressTimer = setInterval(() => this.pollProgress(), 500);
    }

    private finishProgress(): void {
        this.stopProgressPoll();
        this.clearSuccessTimer();
        this.progressVisible = false;
        this.successVisible = false;
    }

    cancelRefresh(): void {
        this.finishProgress();
        this.commentService.cancelRefresh().subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '停止拉取失败');
            }
        }, () => this.nzMessage.error('停止拉取失败'));
    }

    runInBackground(): void {
        this.background = true;
        this.progressVisible = false;
        this.stopProgressPoll();
    }

    private showSuccess(text: string): void {
        this.stopProgressPoll();
        this.successMessage = text;
        this.progressVisible = true;
        if (this.background) {
            this.background = false;
            this.successVisible = true;
            this.scheduleSuccessClose();
            return;
        }
        const total = this.refreshTotal;
        if (total > 0) {
            this.refreshDone = total;
            this.refreshPercent = 100;
        }
        this.clearSuccessTimer();
        this.successTimer = setTimeout(() => {
            this.successTimer = undefined;
            this.successVisible = true;
            this.scheduleSuccessClose();
        }, 400);
    }

    closeSuccess(): void {
        this.clearSuccessTimer();
        this.successVisible = false;
        this.progressVisible = false;
    }

    onMaskClick(event: MouseEvent): void {
        if (this.successVisible && event.target === event.currentTarget) {
            this.closeSuccess();
        }
    }

    private scheduleSuccessClose(): void {
        this.clearSuccessTimer();
        this.successTimer = setTimeout(() => {
            this.successTimer = undefined;
            this.closeSuccess();
        }, 3000);
    }

    private clearSuccessTimer(): void {
        if (this.successTimer) {
            clearTimeout(this.successTimer);
            this.successTimer = undefined;
        }
    }

    private stopProgressPoll(): void {
        if (this.progressTimer) {
            clearInterval(this.progressTimer);
            this.progressTimer = undefined;
        }
    }

    private pollProgress(): void {
        this.commentService.refreshProgress().subscribe(res => {
            if (!this.progressVisible) {
                return;
            }
            if (res && res.success === false) {
                this.stopProgressPoll();
                return;
            }
            const progress = res?.message;
            const total = Number(progress?.total || 0);
            const done = Number(progress?.done || 0);
            this.refreshTotal = total;
            this.refreshDone = done;
            this.refreshPercent = total > 0 ? Math.min(100, Math.round(done * 100 / total)) : 0;
        }, () => this.stopProgressPoll());
    }

    private failRefresh(text: string): void {
        this.failed = true;
        this.message = text;
        this.autoRefreshOn = false;
        this.clearAuto();
        this.modal.error({
            nzTitle: '刷新最新评论失败',
            nzContent: text
        });
    }

    private scheduleAuto(): void {
        this.clearAuto();
        if (!this.autoRefreshOn) {
            return;
        }
        this.autoTimer = setTimeout(() => this.autoRefresh(), AUTO_REFRESH_MS);
    }

    private clearAuto(): void {
        if (this.autoTimer) {
            clearTimeout(this.autoTimer);
            this.autoTimer = undefined;
        }
    }

    private autoRefresh(): void {
        this.autoTimer = undefined;
        if (!this.autoRefreshOn) {
            return;
        }
        if (this.refreshing || this.saving || !this.curlSaved) {
            this.scheduleAuto();
            return;
        }
        this.refresh();
    }

    private applyStat(result?: { todayCount?: number; lastExecuteLabel?: string; totalInserted?: number }): void {
        if (!result?.lastExecuteLabel) {
            return;
        }
        this.todayCount = result.todayCount || 0;
        this.lastExecuteLabel = result.lastExecuteLabel;
        this.totalInserted = result.totalInserted || 0;
    }

    changeStatus(item: DyComment, status: string): void {
        const id = item?.id;
        if (!id || !status || item.status === status) {
            return;
        }
        this.commentService.changeStatus(id, status).subscribe(res => {
            if (res && res.success === false) {
                this.nzMessage.error(res.errorMessage || '状态更新失败');
                return;
            }
            this.nzMessage.success('状态已更新');
            this.grid?.reload();
            this.loadUnread();
        }, () => this.nzMessage.error('状态更新失败'));
    }

    private selectedIds(): string[] {
        const rows = (this.grid?.checkData || []) as DyComment[];
        return rows.map(item => item?.id).filter((id): id is string => !!id);
    }

    private clearChecked(): void {
        this.selectedCount = 0;
        if (this.grid) {
            this.grid.checkData = [];
        }
    }

    openVideo(item: DyComment): void {
        if (item?.videoUrl) {
            window.open(item.videoUrl, '_blank');
        }
    }

    wrapSearch(value: DyCommentSearch): DyCommentSearch {
        const word = (value?.word || '').trim();
        const ipLocation = (value?.ipLocation || '').trim();
        const status = (value?.status || '').trim();
        const platform = (value?.platform || '').trim();
        return {
            deleteFlag: false,
            word: word || undefined,
            content: word || undefined,
            nickname: word || undefined,
            videoTitle: word || undefined,
            ipLocation: ipLocation || undefined,
            status: status || undefined,
            platform: platform || undefined
        };
    }
}
