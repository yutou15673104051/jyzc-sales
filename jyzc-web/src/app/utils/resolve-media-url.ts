import {environment} from 'src/environments/environment';

/**
 * 把库里的相对媒体地址拼成前端可请求的地址（带 /services 前缀）。
 * 外网 http(s) 地址原样返回。
 */
export function resolveMediaUrl(url?: string | null): string {
    if (!url) {
        return '';
    }
    const raw = url.trim();
    if (!raw) {
        return '';
    }
    if (/^(https?:|blob:|data:)/i.test(raw)) {
        return raw;
    }
    if (raw.startsWith('/sys/attachment/')
        || raw.startsWith('/attachment/promoMediaMaterial/')
        || raw.startsWith('/envmonitor/envMonitorFactorItem/')
        || raw.startsWith('/drone/media/')
        || raw.startsWith('/device/cameraFile/')
        || raw.startsWith('/scienceEdu/promo/')
        || raw.startsWith('/scienceEdu/question/')) {
        const base = (environment.baseServerUrl || '/').replace(/\/?$/, '/');
        return base + raw.replace(/^\//, '');
    }
    return raw;
}
