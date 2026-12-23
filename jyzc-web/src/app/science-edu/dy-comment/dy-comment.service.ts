import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';

export interface DyComment extends BaseForm {
    id?: string;
    commentId?: string;
    videoId?: string;
    platform?: string;
    platformLabel?: string;
    videoTitle?: string;
    videoUrl?: string;
    content?: string;
    nickname?: string;
    commentTimeLabel?: string;
    ipLocation?: string;
    status?: string;
}

export interface DyCommentSearch extends Page {
    deleteFlag?: boolean;
    word?: string;
    content?: string;
    nickname?: string;
    videoTitle?: string;
    ipLocation?: string;
    status?: string;
    platform?: string;
}

export interface DyCommentCurlInfo {
    saved?: boolean;
    platform?: string;
    awemeId?: string;
    saveTimeLabel?: string;
    dySaved?: boolean;
    dyAwemeId?: string;
    dySaveTimeLabel?: string;
    ksSaved?: boolean;
    ksAwemeId?: string;
    ksSaveTimeLabel?: string;
}

export interface DyCommentRefreshResult {
    videoCount?: number;
    fetched?: number;
    inserted?: number;
    skipped?: number;
    error?: string;
    cancelled?: boolean;
    todayCount?: number;
    lastExecuteLabel?: string;
    totalInserted?: number;
}

export interface DyCommentRefreshProgress {
    done?: number;
    total?: number;
    running?: boolean;
}

@Injectable({
    providedIn: 'root'
})
export class DyCommentService extends BaseService<DyComment, DyCommentSearch> {

    basePath = 'sales/dyComment';

    constructor(http: HttpClient, injector?: Injector) {
        super(http, injector);
    }

    curlInfo(): Observable<ReturnForm<DyCommentCurlInfo>> {
        return this._http.post<ReturnForm<DyCommentCurlInfo>>(`${this.url}/curlInfo`, {}).pipe(
            catchError(baseHandleError<ReturnForm<DyCommentCurlInfo>>('curlInfo'))
        );
    }

    saveCurl(curl: string): Observable<ReturnForm<DyCommentCurlInfo>> {
        return this._http.post<ReturnForm<DyCommentCurlInfo>>(`${this.url}/curl`, {curl}).pipe(
            catchError(baseHandleError<ReturnForm<DyCommentCurlInfo>>('curl'))
        );
    }

    refreshStat(): Observable<ReturnForm<DyCommentRefreshResult>> {
        return this._http.post<ReturnForm<DyCommentRefreshResult>>(`${this.url}/refreshStat`, {}).pipe(
            catchError(baseHandleError<ReturnForm<DyCommentRefreshResult>>('refreshStat'))
        );
    }

    refresh(): Observable<ReturnForm<DyCommentRefreshResult>> {
        return this._http.post<ReturnForm<DyCommentRefreshResult>>(`${this.url}/refresh`, {}).pipe(
            catchError(baseHandleError<ReturnForm<DyCommentRefreshResult>>('refresh'))
        );
    }

    cancelRefresh(): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/cancelRefresh`, {}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('cancelRefresh'))
        );
    }

    refreshProgress(): Observable<ReturnForm<DyCommentRefreshProgress>> {
        return this._http.post<ReturnForm<DyCommentRefreshProgress>>(`${this.url}/refreshProgress`, {}).pipe(
            catchError(baseHandleError<ReturnForm<DyCommentRefreshProgress>>('refreshProgress'))
        );
    }

    changeStatus(id: string, status: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/status`, {id, status}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('status'))
        );
    }

    unreadCount(): Observable<ReturnForm<number>> {
        return this._http.post<ReturnForm<number>>(`${this.url}/unreadCount`, {}).pipe(
            catchError(baseHandleError<ReturnForm<number>>('unreadCount'))
        );
    }

    markRead(ids: string[]): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/read`, {ids}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('read'))
        );
    }
}
