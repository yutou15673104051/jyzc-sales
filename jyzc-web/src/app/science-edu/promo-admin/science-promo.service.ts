import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';
import {Observable, of} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {BaseAttachmentService} from '../../sys-attachment/base-attachment.service';
import {SysAttachment} from '../../sys-attachment/sys-attachment';

export interface SciencePromo extends BaseForm {
    id?: string;
    version?: number;
    deleteFlag?: boolean;
    coverFile?: string;
    title?: string;
    subtitle?: string;
    summary?: string;
    content?: string;
    publishDate?: string;
    source?: string;
    publisher?: string;
    category?: string;
    status?: string;
    /** 0置顶，1不置顶 */
    topFlag?: number;
}

export interface SciencePromoSearch extends Page {
    deleteFlag?: boolean;
    title?: string;
    category?: string;
    status?: string;
    publishDateStart?: string;
    publishDateEnd?: string;
    searchAll?: boolean;
}

export interface SciencePromoBlock {
    type: 'p' | 'h' | 'img' | 'q';
    text?: string;
    fileId?: string;
    caption?: string;
}

export const SCIENCE_PROMO_CATEGORIES = ['科普文章', '活动通知', '公告'];
export const SCIENCE_PROMO_STATUSES = ['草稿', '已发布', '已下架'];

/** 0 为置顶。 */
export function isPromoTop(item?: { topFlag?: number }): boolean {
    return item?.topFlag === 0;
}

/** 置顶在前；同样置顶时，发布日期越晚越靠前。 */
export function comparePromo(a: SciencePromo, b: SciencePromo): number {
    const top = (isPromoTop(a) ? 0 : 1) - (isPromoTop(b) ? 0 : 1);
    if (top !== 0) {
        return top;
    }
    return (b.publishDate || '').localeCompare(a.publishDate || '');
}

@Injectable({
    providedIn: 'root'
})
export class SciencePromoService extends BaseService<SciencePromo, SciencePromoSearch> implements BaseAttachmentService {

    basePath = 'scienceEdu/promo';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    getPublished(id: string): Observable<ReturnForm<SciencePromo>> {
        return this._http.post<ReturnForm<SciencePromo>>(`${this.url}/getPublished`, {id}).pipe(
            catchError(baseHandleError<ReturnForm<SciencePromo>>('getPublished'))
        );
    }

    listPublished(search: SciencePromoSearch = {}): Observable<ReturnForm<SciencePromo[]>> {
        return this._http.post<ReturnForm<SciencePromo[]>>(`${this.url}/listPublished`, {
            deleteFlag: false,
            ...search
        }).pipe(catchError(baseHandleError<ReturnForm<SciencePromo[]>>('listPublished')));
    }

    uploadAttachment(file: FormData): Observable<ReturnForm<SysAttachment>> {
        return this._http.post<ReturnForm<SysAttachment>>(`${this.url}/uploadAttachment`, file).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment>>('uploadAttachment'))
        );
    }

    getAttachments(ids: string[]): Observable<ReturnForm<SysAttachment[]>> {
        const message = (ids || []).filter(id => !!id).map((id, index) => ({
            id,
            fileName: `图片${index + 1}`,
            fileType: 'image/jpeg',
            picture: true
        } as SysAttachment));
        return of({success: true, message} as ReturnForm<SysAttachment[]>);
    }

    getReadAttachmentUrl(id: string): string {
        return `${this.url}/readAttachment/${id}`;
    }

    getReadAttachmentThumbUrl(id: string): string {
        return this.getReadAttachmentUrl(id);
    }
}

export function parsePromoBlocks(content?: string): SciencePromoBlock[] {
    if (!content || !content.trim()) {
        return [];
    }
    try {
        const parsed = JSON.parse(content);
        if (!Array.isArray(parsed)) {
            return [{type: 'p', text: content}];
        }
        return parsed
            .map(item => normalizeBlock(item))
            .filter((item): item is SciencePromoBlock => !!item);
    } catch {
        return [{type: 'p', text: content}];
    }
}

function normalizeBlock(item: any): SciencePromoBlock | null {
    if (!item || typeof item !== 'object') {
        return null;
    }
    const type = item.type;
    if (type !== 'p' && type !== 'h' && type !== 'img' && type !== 'q') {
        return null;
    }
    return {
        type,
        text: item.text || '',
        fileId: item.fileId || '',
        caption: item.caption || ''
    };
}
