import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';

export interface XhsNote extends BaseForm {
    id?: string;
    noteId?: string;
    title?: string;
    publishTimeText?: string;
    publishTimeLabel?: string;
    keyword?: string;
    publisherName?: string;
    publisherLocation?: string;
    noteUrl?: string;
    status?: string;
    fetchTimeLabel?: string;
}

export interface XhsNoteSearch extends Page {
    deleteFlag?: boolean;
    word?: string;
    keyword?: string;
    title?: string;
    publisherLocation?: string;
    status?: string;
}

export interface XhsNoteImportResult {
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
export class XhsNoteService extends BaseService<XhsNote, XhsNoteSearch> {

    basePath = 'sales/xhsNote';

    constructor(http: HttpClient, injector?: Injector) {
        super(http, injector);
    }

    importCurl(curl: string, keyword: string): Observable<ReturnForm<XhsNoteImportResult>> {
        return this._http.post<ReturnForm<XhsNoteImportResult>>(`${this.url}/import`, {curl, keyword}).pipe(
            catchError(baseHandleError<ReturnForm<XhsNoteImportResult>>('import'))
        );
    }

    changeStatus(id: string, status: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/status`, {id, status}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('status'))
        );
    }

    /** 逻辑删除，数据库行保留。不覆盖 BaseService.remove(ids) */
    removeNote(id: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/remove`, {id}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('remove'))
        );
    }
}
