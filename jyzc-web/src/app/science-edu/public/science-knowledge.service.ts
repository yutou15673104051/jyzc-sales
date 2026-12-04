import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';

export interface SalesKnowledge {
    path?: string;
    title?: string;
    folder?: string;
    content?: string;
}

@Injectable({
    providedIn: 'root'
})
export class ScienceKnowledgeService extends BaseService<SalesKnowledge, any> {

    basePath = 'sales/knowledge';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    listNotes(): Observable<ReturnForm<SalesKnowledge[]>> {
        return this._http.post<ReturnForm<SalesKnowledge[]>>(`${this.url}/list`, {}).pipe(
            catchError(baseHandleError<ReturnForm<SalesKnowledge[]>>('listNotes'))
        );
    }

    detail(path: string): Observable<ReturnForm<SalesKnowledge>> {
        return this._http.post<ReturnForm<SalesKnowledge>>(`${this.url}/detail`, {path}).pipe(
            catchError(baseHandleError<ReturnForm<SalesKnowledge>>('detail'))
        );
    }
}
