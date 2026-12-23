import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';

export interface DyMonitor extends BaseForm {
    id?: string;
    videoId?: string;
    platform?: string;
    platformLabel?: string;
    title?: string;
    videoUrl?: string;
    publisherName?: string;
    addedTimeLabel?: string;
    lastRefreshTimeLabel?: string;
    newCommentCount?: number;
    recent3DayCommentCount?: number;
}

export interface DyMonitorSearch extends Page {
    deleteFlag?: boolean;
    title?: string;
    platform?: string;
}

export interface DyCollectionImportResult {
    fetched?: number;
    inserted?: number;
    skipped?: number;
    error?: string;
}

export interface DyMonitorBatchResult {
    inserted?: number;
    skipped?: number;
}

@Injectable({
    providedIn: 'root'
})
export class DyMonitorService extends BaseService<DyMonitor, DyMonitorSearch> {

    basePath = 'sales/dyMonitor';

    constructor(http: HttpClient, injector?: Injector) {
        super(http, injector);
    }

    importCollection(curl: string): Observable<ReturnForm<DyCollectionImportResult>> {
        return this._http.post<ReturnForm<DyCollectionImportResult>>(`${this.url}/importCollection`, {curl}).pipe(
            catchError(baseHandleError<ReturnForm<DyCollectionImportResult>>('importCollection'))
        );
    }

    add(id: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/add`, {id}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('add'))
        );
    }

    /** 批量加入监控池。已在池里的跳过。 */
    batchAdd(ids: string[]): Observable<ReturnForm<DyMonitorBatchResult>> {
        return this._http.post<ReturnForm<DyMonitorBatchResult>>(`${this.url}/batchAdd`, {ids}).pipe(
            catchError(baseHandleError<ReturnForm<DyMonitorBatchResult>>('batchAdd'))
        );
    }

    /** 移出监控池，并删除该视频已入库的评论。不覆盖 BaseService.remove(ids) */
    removeMonitor(id: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/remove`, {id}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('remove'))
        );
    }
}
