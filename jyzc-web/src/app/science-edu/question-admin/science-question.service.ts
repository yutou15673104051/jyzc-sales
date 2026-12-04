import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseForm, BaseService, Page, ReturnForm} from '@hy/base/core';
import {Observable, of} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {BaseAttachmentService} from '../../sys-attachment/base-attachment.service';
import {SysAttachment} from '../../sys-attachment/sys-attachment';
import {STData} from '@delon/abc/st';

export interface ScienceQuestion extends BaseForm, STData {
    id?: string;
    version?: number;
    deleteFlag?: boolean;
    stem?: string;
    mediaType?: string;
    mediaFile?: string;
    optionA?: string;
    optionB?: string;
    optionC?: string;
    optionD?: string;
    answerIndex?: number;
    explanation?: string;
    status?: string;
}

export interface ScienceQuestionSearch extends Page {
    deleteFlag?: boolean;
    stem?: string;
    mediaType?: string;
    status?: string;
    searchAll?: boolean;
}

export interface ScienceQuestionPublic {
    id?: string;
    stem?: string;
    mediaType?: string;
    mediaFile?: string;
    optionA?: string;
    optionB?: string;
    optionC?: string;
    optionD?: string;
}

export interface ScienceExamItem {
    id?: string;
    stem?: string;
    mediaType?: string;
    mediaFile?: string;
    optionA?: string;
    optionB?: string;
    optionC?: string;
    optionD?: string;
    selected?: number;
    answerIndex?: number;
    right?: boolean;
    explanation?: string;
}

export interface ScienceExamResult {
    score?: number;
    fullScore?: number;
    correct?: number;
    total?: number;
    items?: ScienceExamItem[];
}

@Injectable({
    providedIn: 'root'
})
export class ScienceQuestionService extends BaseService<ScienceQuestion, ScienceQuestionSearch> implements BaseAttachmentService {

    basePath = 'scienceEdu/question';

    /** 回填已有题干媒体时，按当前题目类型决定预览 */
    previewAsVideo = false;

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    draw(size = 10): Observable<ReturnForm<ScienceQuestionPublic[]>> {
        return this._http.post<ReturnForm<ScienceQuestionPublic[]>>(`${this.url}/draw`, {size}).pipe(
            catchError(baseHandleError<ReturnForm<ScienceQuestionPublic[]>>('draw'))
        );
    }

    enable(ids: string[]): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/batchEnable`, {keyIds: ids}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('batchEnable'))
        );
    }

    disable(ids: string[]): Observable<ReturnForm<string>> {
        return this._http.post<ReturnForm<string>>(`${this.url}/batchDisable`, {keyIds: ids}).pipe(
            catchError(baseHandleError<ReturnForm<string>>('batchDisable'))
        );
    }

    grade(answers: Array<{ id: string; selected: number }>): Observable<ReturnForm<ScienceExamResult>> {
        return this._http.post<ReturnForm<ScienceExamResult>>(`${this.url}/grade`, {
            payload: JSON.stringify(answers)
        }).pipe(catchError(baseHandleError<ReturnForm<ScienceExamResult>>('grade')));
    }

    uploadAttachment(file: FormData): Observable<ReturnForm<SysAttachment>> {
        return this._http.post<ReturnForm<SysAttachment>>(`${this.url}/uploadAttachment`, file).pipe(
            catchError(baseHandleError<ReturnForm<SysAttachment>>('uploadAttachment'))
        );
    }

    getAttachments(ids: string[]): Observable<ReturnForm<SysAttachment[]>> {
        const video = this.previewAsVideo;
        const message = (ids || [])
            .map(id => (id || '').trim())
            .filter(id => !!id && id !== 'null' && id !== 'undefined')
            .map((id, index) => ({
                id,
                fileName: video ? `视频${index + 1}.mp4` : `图片${index + 1}`,
                fileType: video ? 'video/mp4' : 'image/jpeg',
                picture: !video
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
