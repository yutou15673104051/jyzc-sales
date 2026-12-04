import {Injectable, Injector} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {baseHandleError, BaseService, ReturnForm} from '@hy/base/core';
import {Observable} from 'rxjs';
import {catchError} from 'rxjs/operators';

export interface ScienceTaxonNode {
    name?: string;
    latin?: string;
    level?: string;
    id?: string;
    children?: ScienceTaxonNode[];
}

export interface ScienceSpeciesSection {
    title?: string;
    text?: string;
}

export interface ScienceSpeciesDetail {
    id?: string;
    kind?: string;
    name?: string;
    latin?: string;
    className?: string;
    familyName?: string;
    genusName?: string;
    protectLevel?: string;
    tags?: string[];
    sections?: ScienceSpeciesSection[];
    fileList?: string;
    fidStr?: string;
    videoList?: string;
    videoFidStr?: string;
}

export interface ScienceHomeSummary {
    staffCount?: number;
    estateCount?: number;
    dealCount?: number;
    knowledgeCount?: number;
    questionCount?: number;
}

@Injectable({
    providedIn: 'root'
})
export class ScienceSpeciesService extends BaseService<ScienceSpeciesDetail, any> {

    basePath = 'scienceEdu/species';

    constructor(_http2: HttpClient, _injector2?: Injector) {
        super(_http2, _injector2);
    }

    summary(): Observable<ReturnForm<ScienceHomeSummary>> {
        return this._http.post<ReturnForm<ScienceHomeSummary>>(`${this.url}/summary`, {}).pipe(
            catchError(baseHandleError<ReturnForm<ScienceHomeSummary>>('summary'))
        );
    }

    tree(kind: string): Observable<ReturnForm<ScienceTaxonNode[]>> {
        return this._http.post<ReturnForm<ScienceTaxonNode[]>>(`${this.url}/tree`, {kind}).pipe(
            catchError(baseHandleError<ReturnForm<ScienceTaxonNode[]>>('tree'))
        );
    }

    detail(kind: string, id: string): Observable<ReturnForm<ScienceSpeciesDetail>> {
        return this._http.post<ReturnForm<ScienceSpeciesDetail>>(`${this.url}/detail`, {kind, id}).pipe(
            catchError(baseHandleError<ReturnForm<ScienceSpeciesDetail>>('detail'))
        );
    }
}
