import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {Observable, of} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {BaseAttachmentService} from '../../../sys-attachment/base-attachment.service';
import {SysAttachment} from '../../../sys-attachment/sys-attachment';
import {SysAttachmentService} from '../../../sys-attachment/sys-attachment.service';
import {AnimalDirectory} from '../entity/animal-directory';
import {AnimalDirectorySearchForm} from '../entity/animal-directory-search-form';

/**
 * 销售人员名录
 */
@Injectable({
    providedIn: 'root'
})
export class AnimalDirectoryService extends BaseService<AnimalDirectory, AnimalDirectorySearchForm>
    implements BaseAttachmentService {

    basePath = 'sales/staff';

    constructor(
        _http2: HttpClient,
        private sysAttachmentService: SysAttachmentService,
        _injector2?: Injector
    ) {
        super(_http2, _injector2);
    }

    getAttachments(ids: string[]): Observable<ReturnForm<SysAttachment[]>> {
        const message = (ids || [])
            .map(id => (id || '').trim())
            .filter(id => !!id && id !== 'null' && id !== 'undefined')
            .map((id, index) => ({
                id,
                fileName: `照片${index + 1}`,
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
