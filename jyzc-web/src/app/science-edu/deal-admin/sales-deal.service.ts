import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';
import {Observable, of} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {BaseAttachmentService} from '../../sys-attachment/base-attachment.service';
import {SysAttachment} from '../../sys-attachment/sys-attachment';
import {SysAttachmentService} from '../../sys-attachment/sys-attachment.service';

export interface SalesDeal extends BaseForm {
    id?: string;
    version?: number;
    deleteFlag?: boolean;
    estateId?: string;
    estateName?: string;
    dealDate?: string;
    dealPrice?: string;
    areaSize?: string;
    bizMode?: string;
    title?: string;
    content?: string;
    coverFile?: string;
    status?: string;
    coverIds?: string;
}

export interface SalesDealSearch extends Page {
    deleteFlag?: boolean;
    title?: string;
    estateName?: string;
    bizMode?: string;
    status?: string;
}

@Injectable({
    providedIn: 'root'
})
export class SalesDealService extends BaseService<SalesDeal, SalesDealSearch> implements BaseAttachmentService {

    basePath = 'sales/deal';

    constructor(
        _http2: HttpClient,
        private sysAttachmentService: SysAttachmentService,
        _injector2?: Injector
    ) {
        super(_http2, _injector2);
    }

    listPublished(): Observable<ReturnForm<SalesDeal[]>> {
        return this._http.post<ReturnForm<SalesDeal[]>>(`${this.url}/listPublished`, {}).pipe(
            catchError(baseHandleError<ReturnForm<SalesDeal[]>>('listPublished'))
        );
    }

    getPublished(id: string): Observable<ReturnForm<SalesDeal>> {
        return this._http.post<ReturnForm<SalesDeal>>(`${this.url}/getPublished`, {id}).pipe(
            catchError(baseHandleError<ReturnForm<SalesDeal>>('getPublished'))
        );
    }

    getAttachments(ids: string[]): Observable<ReturnForm<SysAttachment[]>> {
        const message = (ids || [])
            .map(id => (id || '').trim())
            .filter(id => !!id && id !== 'null' && id !== 'undefined')
            .map((id, index) => ({
                id,
                fileName: `封面${index + 1}`,
                fileType: 'image/jpeg',
                picture: true
            } as SysAttachment));
        return of({success: true, message} as ReturnForm<SysAttachment[]>);
    }

    uploadAttachment(file: FormData): Observable<ReturnForm<SysAttachment>> {
        return this._http.post<ReturnForm<SysAttachment>>(`${this.url}/uploadAttachment`, file).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment>>('uploadAttachment'))
        );
    }

    getReadAttachmentUrl(id: string): string {
        return this.sysAttachmentService.getReadAttachmentUrl(id);
    }

    getReadAttachmentThumbUrl(id: string): string {
        return this.sysAttachmentService.getReadAttachmentUrl(id);
    }
}
