import {Observable, of} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {Injector} from '@angular/core';
import {BaseService, Page, ReturnForm, ReturnPage} from '@hy/base/core';

/**
 * 带模拟数据的 BaseService。
 * 后台就绪后：删掉 mockRows，并改回 extends BaseService，去掉本类引用即可。
 */
export abstract class MockListBaseService<F, S extends Page> extends BaseService<F, S> {

    /**
     * 模拟列表数据（子类赋值）
     */
    protected abstract mockRows: F[];

    constructor(_http: HttpClient, _injector?: Injector) {
        super(_http, _injector);
    }

    override listWithPage(searchForm: S): Observable<ReturnForm<ReturnPage<F>>> {
        const page = Number(searchForm?.page) || 1;
        const size = Number(searchForm?.rows) || 10;
        const all = this.mockRows || [];
        const start = (page - 1) * size;
        const rows = all.slice(start, start + size);
        return of({
            success: true,
            message: {
                rows,
                total: all.length
            }
        });
    }

    override list(_searchForm: S): Observable<ReturnForm<F[]>> {
        return of({
            success: true,
            message: [...(this.mockRows || [])]
        });
    }

    override get(_id: string): Observable<ReturnForm<F>> {
        return of({
            success: true,
            message: (this.mockRows && this.mockRows[0]) as F
        });
    }

    override commit(entity: F): Observable<ReturnForm<F>> {
        return of({
            success: true,
            message: entity
        });
    }

    override remove(_ids: string[]): Observable<ReturnForm<string>> {
        return of({
            success: true,
            message: 'ok'
        });
    }
}
