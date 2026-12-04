import {Injectable} from '@angular/core';
import {
    HttpEvent,
    HttpHandler,
    HttpInterceptor,
    HttpRequest,
    HttpResponse
} from '@angular/common/http';
import {Observable, of} from 'rxjs';

/**
 * 跳过远程 i18n 接口请求，返回空成功结果，继续使用本地内置文案。
 */
@Injectable()
export class I18nApiInterceptor implements HttpInterceptor {

    intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
        if (!req.url.includes('/sys/i18n/gets/')) {
            return next.handle(req);
        }
        return of(new HttpResponse({
            status: 200,
            body: {
                success: true,
                message: {}
            }
        }));
    }
}
