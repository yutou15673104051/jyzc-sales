import {Injectable, Type} from '@angular/core';
import {Observable} from 'rxjs';
import {Routes} from '@angular/router';
import {LazyLoaderCacheService} from '@hy/main/core';

/**
 * 生物资源模块懒加载注册
 */
@Injectable({
    providedIn: 'root'
})
export class BiologyLazyLoaderService {

    constructor(private lazyLoaderService: LazyLoaderCacheService) {
        this.register('BIOLOGY_ANIMAL_DIRECTORY', () =>
            import('./animal-directory/animal-directory.module').then(m => m.AnimalDirectoryRoutingModule)
        );
        this.register('BIOLOGY_PLANT_DIRECTORY', () =>
            import('./plant-directory/plant-directory.module').then(m => m.PlantDirectoryRoutingModule)
        );
    }

    private register(key: string, loader: () => Promise<Type<any>>) {
        this.lazyLoaderService.register(
            key,
            new Observable<Type<any> | Routes>(subscriber => {
                loader().then(moduleType => {
                    subscriber.next(moduleType);
                    subscriber.complete();
                });
            })
        );
    }
}
