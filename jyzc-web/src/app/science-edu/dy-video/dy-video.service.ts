import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';

export interface DyVideo extends BaseForm {
    id?: string;
    videoId?: string;
    title?: string;
    publishTimeText?: string;
    publishTimeLabel?: string;
    keyword?: string;
    publisherName?: string;
    publisherLocation?: string;
    videoUrl?: string;
    status?: string;
    fetchTimeLabel?: string;
}

export interface DyVideoSearch extends Page {
    deleteFlag?: boolean;
    word?: string;
    keyword?: string;
    title?: string;
    publisherLocation?: string;
    status?: string;
}

export interface DyVideoImportResult {
    keyword?: string;
    keywords?: string;
    page?: number;
    fetched?: number;
    inserted?: number;
    skipped?: number;
    filtered?: number;
    error?: string;
}

@Injectable({
    providedIn: 'root'
})
export class DyVideoService extends BaseService<DyVideo, DyVideoSearch> {

    basePath = 'sales/dyVideo';

    constructor(http: HttpClient, injector?: Injector) {
        super(http, injector);
    }

    importCurl(curl: string, keyword: string): Observable<ReturnForm<DyVideoImportResult>> {
        return this._http.post<ReturnForm<DyVideoImportResult>>(`${this.url}/import`, {curl, keyword}).pipe(
            catchError(baseHandleError<ReturnForm<DyVideoImportResult>>('import'))
        );
    }

    changeStatus(id: string, status: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/status`, {id, status}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('status'))
        );
    }

    /** 逻辑删除，数据库行保留。不覆盖 BaseService.remove(ids) */
    removeVideo(id: string): Observable<ReturnForm<string>> {
        return this.removeVideos([id]);
    }

    /** 批量逻辑删除。 */
    removeVideos(ids: string[]): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/remove`, {ids}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('remove'))
        );
    }
}
