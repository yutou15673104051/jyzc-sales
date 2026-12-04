import {Injectable, Injector} from '@angular/core';
import {HyMessageSearchForm} from '../entity/hy-message-search-form';
import {HyMessage} from '../entity/hy-message';
import {BASE_HTTP_OPTIONS, baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {HyMessageRead} from '../entity/hy-message-read';

/**
 * 消息通知服务
 */
@Injectable({
    providedIn: 'root'
})
export class HyMessageService extends BaseService<HyMessage, HyMessageSearchForm> {

    basePath = 'hy/message';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    public getReceiveUserRead(messageId: string): Observable<ReturnForm<HyMessageRead[]>> {
        return this._http.post<ReturnForm<HyMessageRead[]>>(`${this.url}/getReceiveUserRead`, {
            messageId: messageId,
        }, BASE_HTTP_OPTIONS).pipe(
            catchError(baseHandleError<ReturnForm<HyMessageRead[]>>('post'))
        );
    }
}
