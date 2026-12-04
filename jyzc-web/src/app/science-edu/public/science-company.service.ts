import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';

export interface SalesMaterial {
    id?: string;
    category?: string;
    title?: string;
    highlight?: string;
    content?: string;
    sortNo?: number;
    status?: string;
}

@Injectable({
    providedIn: 'root'
})
export class ScienceCompanyService extends BaseService<SalesMaterial, any> {

    basePath = 'sales/material';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    listPublished(): Observable<ReturnForm<SalesMaterial[]>> {
        return this._http.post<ReturnForm<SalesMaterial[]>>(`${this.url}/listPublished`, {}).pipe(
            catchError(baseHandleError<ReturnForm<SalesMaterial[]>>('listPublished'))
        );
    }
}
