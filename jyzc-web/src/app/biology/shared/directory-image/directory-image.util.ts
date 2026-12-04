import {resolveMediaUrl} from '../../../utils/resolve-media-url';

export interface DirectoryImageSource {
    fileList?: string;
    fidStr?: string;
}

/** 名录图片。operate 为 add 表示本次新增，delete 表示本次删除，没有该字段表示仍保留。 */
export interface DirectoryFileItem {
    id?: string;
    fileFid?: string;
    fileUrl?: string;
    url?: string;
    path?: string;
    fileType?: string;
    operate?: 'add' | 'delete' | string;
}

export const DIRECTORY_IMAGE_OPERATE_ADD = 'add';
export const DIRECTORY_IMAGE_OPERATE_DELETE = 'delete';

const FILE_URL_PATTERN = /"(?:url|fileUrl|path)"\s*:\s*"([^"]+)"/g;

/**
 * 从名录的 fileList / fidStr 解析全部图片地址（去重，保持原有顺序）。
 */
export function resolveDirectoryImageUrls(
    source: DirectoryImageSource,
    readAttachmentUrl: (id: string) => string
): string[] {
    const urls: string[] = [];
    const seen = new Set<string>();

    const add = (raw?: string) => {
        const url = resolveMediaUrl(raw);
        if (!url || seen.has(url)) {
            return;
        }
        seen.add(url);
        urls.push(url);
    };

    collectFromFileList(source.fileList, readAttachmentUrl, add, true);
    (source.fidStr || '').split(/[,;]/).forEach(item => {
        const fid = item.trim();
        if (fid) {
            add(readAttachmentUrl(fid));
        }
    });

    return urls;
}

/**
 * 取出当前仍有效的图片，供修改表单回填。已标记删除的不回填。
 */
export function collectEditableDirectoryImages(source: DirectoryImageSource): DirectoryFileItem[] {
    const items: DirectoryFileItem[] = [];
    const seen = new Set<string>();
    parseDirectoryFileItems(source.fileList).forEach(item => {
        if (isDeletedDirectoryImage(item)) {
            return;
        }
        const id = directoryFileId(item);
        if (id) {
            if (seen.has(id)) {
                return;
            }
            seen.add(id);
            items.push({...item, id});
            return;
        }
        items.push({...item});
    });
    splitDirectoryIds(source.fidStr).forEach(id => {
        if (seen.has(id)) {
            return;
        }
        seen.add(id);
        items.push({
            id,
            fileUrl: `/sys/attachment/read/${id}`
        });
    });
    return items;
}

/**
 * 用打开表单时的图片和提交时还在的附件 id，生成带新增、删除标记的 fileList。
 * fidStr 只保留仍在的附件。
 */
export function buildDirectoryFileList(
    original: DirectoryFileItem[],
    currentIdsRaw?: string
): { fileList: string; fidStr: string } {
    const currentIds = splitDirectoryIds(currentIdsRaw);
    const currentSet = new Set(currentIds);
    const originalById = new Map<string, DirectoryFileItem>();
    const urlOnly: DirectoryFileItem[] = [];
    (original || []).forEach(item => {
        const id = directoryFileId(item);
        if (id) {
            if (!originalById.has(id)) {
                originalById.set(id, item);
            }
            return;
        }
        urlOnly.push(withoutOperate(item));
    });

    const result: DirectoryFileItem[] = [];
    currentIds.forEach(id => {
        const existing = originalById.get(id);
        if (existing) {
            result.push(withoutOperate(existing));
            return;
        }
        result.push({
            id,
            fileUrl: `/sys/attachment/read/${id}`,
            operate: DIRECTORY_IMAGE_OPERATE_ADD
        });
    });
    originalById.forEach((item, id) => {
        if (currentSet.has(id)) {
            return;
        }
        result.push({
            ...item,
            id,
            operate: DIRECTORY_IMAGE_OPERATE_DELETE
        });
    });
    urlOnly.forEach(item => result.push(item));
    return {
        fileList: result.length ? JSON.stringify(result) : '',
        fidStr: currentIds.join(',')
    };
}

export function splitDirectoryIds(raw?: string): string[] {
    const ids: string[] = [];
    const seen = new Set<string>();
    (raw || '').split(/[,;]/).forEach(item => {
        const id = item.trim();
        if (!id || seen.has(id)) {
            return;
        }
        seen.add(id);
        ids.push(id);
    });
    return ids;
}

function parseDirectoryFileItems(fileList?: string): DirectoryFileItem[] {
    if (!fileList || !fileList.trim()) {
        return [];
    }
    const raw = fileList.trim();
    if (raw.startsWith('http') || raw.startsWith('/') || raw.startsWith('blob:') || raw.startsWith('data:')) {
        return [{fileUrl: raw}];
    }
    try {
        const parsed = JSON.parse(raw);
        const list = Array.isArray(parsed) ? parsed : parsed ? [parsed] : [];
        return list
            .map(item => normalizeDirectoryFileItem(item))
            .filter((item): item is DirectoryFileItem => !!item);
    } catch {
        return [];
    }
}

function normalizeDirectoryFileItem(item: any): DirectoryFileItem | null {
    if (!item) {
        return null;
    }
    if (typeof item === 'string') {
        return {fileUrl: item};
    }
    if (typeof item !== 'object') {
        return null;
    }
    return {...item};
}

function isDeletedDirectoryImage(item: DirectoryFileItem): boolean {
    return item?.operate === DIRECTORY_IMAGE_OPERATE_DELETE;
}

function directoryFileId(item: DirectoryFileItem): string {
    const id = item?.id || item?.fileFid;
    return id ? String(id).trim() : '';
}

function withoutOperate(item: DirectoryFileItem): DirectoryFileItem {
    const copy = {...item};
    delete copy.operate;
    return copy;
}

function collectFromFileList(
    fileList: string | undefined,
    readAttachmentUrl: (id: string) => string,
    add: (raw?: string) => void,
    skipDeleted: boolean
): void {
    if (!fileList || !fileList.trim()) {
        return;
    }
    const raw = fileList.trim();
    if (raw.startsWith('http') || raw.startsWith('/') || raw.startsWith('blob:') || raw.startsWith('data:')) {
        add(raw);
        return;
    }
    try {
        const parsed = JSON.parse(raw);
        const list = Array.isArray(parsed) ? parsed : parsed ? [parsed] : [];
        list.forEach(item => {
            if (skipDeleted && item && typeof item === 'object' && item.operate === DIRECTORY_IMAGE_OPERATE_DELETE) {
                return;
            }
            add(extractItemUrl(item, readAttachmentUrl));
        });
        return;
    } catch {
        // fall through
    }
    FILE_URL_PATTERN.lastIndex = 0;
    let match: RegExpExecArray | null = FILE_URL_PATTERN.exec(raw);
    while (match) {
        add(match[1]);
        match = FILE_URL_PATTERN.exec(raw);
    }
}

function extractItemUrl(item: any, readAttachmentUrl: (id: string) => string): string {
    if (!item) {
        return '';
    }
    if (typeof item === 'string') {
        return item;
    }
    const fromField = item.url || item.fileUrl || item.path || '';
    if (fromField) {
        return fromField;
    }
    const id = item.id || item.fileFid;
    return id ? readAttachmentUrl(String(id)) : '';
}
