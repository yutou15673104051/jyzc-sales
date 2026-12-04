import {Injectable, Injector} from '@angular/core';
import {BASE_HTTP_OPTIONS, baseHandleError, Page, ReturnForm, ReturnPage} from '@hy/base/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {environment} from "src/environments/environment";
import {SimpleMessage} from "src/app/main/message/simple-message";

/**
 * 消息通知服务
 */
@Injectable({
    providedIn: 'root'
})
export class MainMessageService {

    basePath = 'hy/message';

    constructor(private _http: HttpClient, _injector2?: Injector) {
    }

    get url(): string {
        return `${environment.baseServerUrl}${this.basePath}`;
    }

    public getByUser(page: Page & {type?: string}): Observable<ReturnForm<ReturnPage<SimpleMessage>>> {
        return this._http.post<ReturnForm<ReturnPage<SimpleMessage>>>(`${this.url}/getByUser`, page, BASE_HTTP_OPTIONS).pipe(
            catchError(baseHandleError<ReturnForm<ReturnPage<SimpleMessage>>>('getByUser'))
        );
    }

    public readMessage(id: string): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/readMessage`, {
            id: id
        }, BASE_HTTP_OPTIONS).pipe(
            catchError(baseHandleError<ReturnForm<string>>('readMessage'))
        );
    }
}
