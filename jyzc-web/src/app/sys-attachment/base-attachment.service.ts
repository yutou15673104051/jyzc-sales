import {SysAttachment} from './sys-attachment';
import {Observable} from 'rxjs';
import {ReturnForm} from '@hy/base/core';

/**
 * 基础附件服务
 */
export interface BaseAttachmentService {

    /**
     * 根据多个附件id查询
     * @param ids 主键集
     * @param params 其他参数
     */
    getAttachments(ids: string[], params?: { [key: string]: any }): Observable<ReturnForm<SysAttachment[]>>;

    /**
     * 上传附件
     * @param file 文件
     * @param params 其他参数
     */
    uploadAttachment(file: FormData, params?: { [key: string]: any }): Observable<ReturnForm<SysAttachment>>;

    /**
     * 获取读取附件url
     * @param id 主键
     * @param params 其他参数
     */
    getReadAttachmentUrl(id, params?: { [key: string]: any }): string;

    /**
     * 获取读取缩略图url
     * @param id 主键
     * @param params 其他参数
     */
    getReadAttachmentThumbUrl(id, params?: { [key: string]: any }): string;
}
