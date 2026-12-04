import {Injectable, Injector} from '@angular/core';
import {SysAttachmentSearchForm} from './sys-attachment-search-form';
import {SysAttachment} from './sys-attachment';
import {baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {catchError, Observable, of} from 'rxjs';
import {HttpClient} from "@angular/common/http";
import {BaseAttachmentService} from './base-attachment.service';

/**
 * 机构服务
 */
@Injectable({
    providedIn: 'root'
})
export class SysAttachmentService extends BaseService<SysAttachment, SysAttachmentSearchForm> implements BaseAttachmentService {

    basePath = 'sys/attachment';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    /**
     * 根据多个附件id查询
     * @param ids 主键集
     */
    getAttachments(ids: string[]): Observable<ReturnForm<SysAttachment[]>> {
        return this._http.post<ReturnForm<SysAttachment[]>>(`${this.url}/gets`, {['ids']: ids}).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment[]>>('gets'))
        );
    }

    uploadAttachment(file: FormData): Observable<ReturnForm<SysAttachment>> {
        return this._http.post<ReturnForm<SysAttachment>>(`${this.url}/upload`, file).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment[]>>('upload'))
        );
    }

    getReadAttachmentUrl(id): string {
        return `${this.url}/read/${id}`;
    }

    getReadAttachmentThumbUrl(id): string {
        return `${this.url}/read/thumb/${id}`;
    }

    getUploadAttachmentPath() {
        return `${this.url}/upload`;
    }

    /**
     * 根据文件md5获取文件已经上传完的分片
     * @param fileMd5 文件md5
     */
    getUploadShardFinished(fileMd5: string): Observable<ReturnForm<number[]>> {
        return this._http.post<ReturnForm<number[]>>(`${this.url}/getUploadShardFinished`, {
            fileMd5: fileMd5
        }).pipe(
            catchError(baseHandleError<ReturnForm<number[]>>('getUploadShardFinished'))
        );
    }


    /**
     * 根据多个附件id查询
     * @param realUrl 地址
     * @param ids 主键集
     * @param params 附加参数
     */
    getAttachments2(realUrl: string, ids: string[], params?: {
        [key: string]: any
    }): Observable<ReturnForm<SysAttachment[]>> {
        if (!ids
            || ids.length === 0
            || (ids.length === 1 && (ids[0] === 'null' || ids[0] === 'undefined'))) {
            return of({success: true, message: []} as ReturnForm<SysAttachment[]>);
        }
        return this._http.post<ReturnForm<SysAttachment[]>>(`${realUrl}/getAttachments`, Object.assign({}, {
            ['attachmentIds']: ids,
        }, params)).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment[]>>('getAttachments'))
        );
    }

    /**
     * 上传附件
     * @param realUrl 真识地址
     * @param file 文件
     * @param params 参数
     */
    uploadAttachment2(realUrl: string, file: FormData, params?: {
        [key: string]: any
    }): Observable<ReturnForm<SysAttachment>> {
        for (const key in params) {
            file.append(key, params[key]);
        }

        return this._http.post<ReturnForm<SysAttachment>>(`${realUrl}/uploadAttachment`, file).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment[]>>('uploadAttachment'))
        );
    }

    /**
     * 获取附件真识地址
     * @param realUrl 地址
     * @param id 标识
     * @param params 参数
     */
    getReadAttachmentUrl2(realUrl: string, id, params?: { [key: string]: any }): string {

        let v = '';
        for (const key in params) {
            if (params[key]) {
                v += `&${key}=${encodeURIComponent(params[key])}`;
            }
        }
        return `${realUrl}/readAttachment/${id}?${v.substring(1)}`;
    }

    /**
     * 获取范围
     * @param realUrl 地址
     * @param id 标识
     * @param params 参数
     */
    getReadForRangeAttachment2(realUrl: string, id, params?: { [key: string]: any }): string {

        let v = '';
        for (const key in params) {
            if (params[key]) {
                v += `&${key}=${encodeURIComponent(params[key])}`;
            }
        }
        return `${realUrl}/readForRangeAttachment/${id}?${v.substring(1)}`;
    }

    /**
     * 获取缩略图
     * @param realUrl 地址
     * @param id 标识
     * @param params 参数
     */
    getReadAttachmentThumbUrl2(realUrl: string, id, params?: { [key: string]: any }): string {
        let v = '';
        for (const key in params) {
            if (params[key]) {
                v += `&${key}=${encodeURIComponent(params[key])}`;
            }
        }
        return `${realUrl}/readAttachment/thumb/${id}?${v.substring(1)}`;
    }

    getUploadAttachmentPath2(realUrl: string) {
        return `${realUrl}/uploadAttachment`;
    }
}
