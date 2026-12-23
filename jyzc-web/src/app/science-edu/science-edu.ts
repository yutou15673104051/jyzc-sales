/** 免登录入口，二维码指向 #/science */
export const SCIENCE_EDU_PUBLIC_PATH = '/science';

/** 系统管理里「科普宣传」菜单的 loadChildren */
export const SCIENCE_EDU_LAZY_KEY = 'SCIENCE_EDU';

/** 宣传材料管理 */
export const SCIENCE_EDU_PROMO_LAZY_KEY = 'SCIENCE_EDU_PROMO';

/** 题库管理 */
export const SCIENCE_EDU_QUESTION_LAZY_KEY = 'SCIENCE_EDU_QUESTION';

/** 成交业务 */
export const SALES_DEAL_LAZY_KEY = 'SALES_DEAL';

/** 小红书笔记。菜单 loadChildren 填这个编码 */
export const XHS_NOTE_LAZY_KEY = 'XHS_NOTE';

/** 抖音视频。菜单 loadChildren 填这个编码 */
export const DY_VIDEO_LAZY_KEY = 'DY_VIDEO';

/** 监控池管理。菜单 loadChildren 填这个编码 */
export const DY_MONITOR_LAZY_KEY = 'DY_MONITOR';

/** 评论监控。菜单 loadChildren 填这个编码 */
export const DY_COMMENT_LAZY_KEY = 'DY_COMMENT';

export function isScienceEduMenu(menu?: { name?: string; loadChildren?: string }): boolean {
    if (!menu) {
        return false;
    }
    if ((menu.name || '').trim() === '科普宣传') {
        return true;
    }
    const key = String(menu.loadChildren || '').split('|')[0].split('>')[0].trim();
    return key === SCIENCE_EDU_LAZY_KEY;
}

export function isScienceEduPublicUrl(url: string): boolean {
    const path = (url || '').split('?')[0];
    return path === SCIENCE_EDU_PUBLIC_PATH || path.indexOf(SCIENCE_EDU_PUBLIC_PATH + '/') === 0;
}

/** 用当前站点地址生成手机可打开的科普宣传链接 */
export function scienceEduPublicUrl(): string {
    const base = window.location.href.split('#')[0];
    return `${base}#${SCIENCE_EDU_PUBLIC_PATH}`;
}

/** 在独立窗口打开科普宣传，当前页面保持不动 */
export function openScienceEduWindow(menu?: { code?: string }): void {
    const code = ((menu && menu.code) || scienceEduCodeFromLocation()).trim();
    if (!code) {
        return;
    }
    const base = window.location.href.replace(window.location.hash, '');
    window.open(`${base}#/one/${code}`, '_blank', 'noopener,noreferrer');
}

function scienceEduCodeFromLocation(): string {
    const path = window.location.hash.replace(/^#/, '').split('?')[0];
    const parts = path.split('/').filter(Boolean);
    if (parts[0] === 'index' || parts[0] === 'one') {
        return parts[1] || '';
    }
    return '';
}
