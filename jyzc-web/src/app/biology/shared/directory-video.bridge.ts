import {of} from 'rxjs';
import {ReturnForm} from '@hy/base/core';
import {BaseAttachmentService} from '../../sys-attachment/base-attachment.service';
import {SysAttachment} from '../../sys-attachment/sys-attachment';

/**
 * 名录视频和图片共用上传接口，预览时按视频回填，避免被当成图片。
 */
export function createVideoAttachmentBridge(host: BaseAttachmentService): BaseAttachmentService {
    const bridge = {
        getAttachments(ids: string[]) {
            const message = (ids || [])
                .map(id => (id || '').trim())
                .filter(id => !!id && id !== 'null' && id !== 'undefined')
                .map((id, index) => ({
                    id,
                    fileName: `视频${index + 1}.mp4`,
                    fileType: 'video/mp4',
                    picture: false
                } as SysAttachment));
            return of({success: true, message} as ReturnForm<SysAttachment[]>);
        },
        uploadAttachment: (file, params) => host.uploadAttachment(file, params),
        getReadAttachmentUrl: (id, params) => host.getReadAttachmentUrl(id, params),
        getReadAttachmentThumbUrl: (id, params) => host.getReadAttachmentUrl(id, params)
    };
    // 分片和带进度的整文件上传都从这里取地址。桥对象本身没有 url，视频会一直停在 0%。
    Object.defineProperty(bridge, 'url', {
        enumerable: true,
        get: () => (host as BaseAttachmentService & { url?: string }).url
    });
    return bridge;
}
