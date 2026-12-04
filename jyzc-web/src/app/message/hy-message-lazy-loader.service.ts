import {Injectable, Type} from '@angular/core';
import {Observable} from 'rxjs';
import {Routes} from '@angular/router';
import {LazyLoaderCacheService} from "@hy/main/core";

@Injectable({
    providedIn: 'root'
})
export class HyMessageLazyLoaderService {

    constructor(private lazyLoaderService: LazyLoaderCacheService) {
        this.lazyLoaderService.register(
            'hy-message',
            new Observable<Type<any> | Routes>(subscriber => {
                import('./hy-message.module').then(m => {
                    subscriber.next(m.HyMessageModule);
                    subscriber.complete();
                });
            })
        );
    }
}
