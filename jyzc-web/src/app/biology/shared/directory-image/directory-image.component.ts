import {Component, ElementRef, Input, OnChanges, OnDestroy, SimpleChanges, ViewChild} from '@angular/core';
import Viewer from 'viewerjs';
import {SysAttachmentService} from '../../../sys-attachment/sys-attachment.service';
import {resolveMediaUrl} from '../../../utils/resolve-media-url';
import {resolveDirectoryImageUrls} from './directory-image.util';

@Component({
    selector: 'biology-directory-image',
    templateUrl: './directory-image.component.html',
    styleUrls: ['./directory-image.component.less']
})
export class BiologyDirectoryImageComponent implements OnChanges, OnDestroy {

    @ViewChild('gallery') gallery?: ElementRef<HTMLUListElement>;

    @Input() fileList?: string;
    @Input() fidStr?: string;
    @Input() urls?: string[];

    resolvedUrls: string[] = [];

    private viewer: Viewer | null = null;

    constructor(private sysAttachmentService: SysAttachmentService) {
    }

    ngOnChanges(changes: SimpleChanges): void {
        this.resolvedUrls = this.buildUrls();
        this.destroyViewer();
    }

    ngOnDestroy(): void {
        this.destroyViewer();
    }

    get hasImages(): boolean {
        return this.resolvedUrls.length > 0;
    }

    get coverUrl(): string {
        return this.resolvedUrls[0] || '';
    }

    get count(): number {
        return this.resolvedUrls.length;
    }

    openPreview(event: Event): void {
        event.preventDefault();
        event.stopPropagation();
        if (!this.hasImages || !this.gallery?.nativeElement) {
            return;
        }
        this.destroyViewer();
        this.viewer = new Viewer(this.gallery.nativeElement, {
            toolbar: {
                zoomOut: true,
                zoomIn: true,
                reset: true,
                prev: true,
                next: true,
                rotateLeft: true,
                rotateRight: true
            },
            navbar: this.resolvedUrls.length > 1,
            title: false,
            button: true,
            backdrop: true,
            loop: false,
            hidden: () => this.destroyViewer()
        });
        this.viewer.show();
    }

    private destroyViewer(): void {
        if (!this.viewer) {
            return;
        }
        const current = this.viewer;
        this.viewer = null;
        current.destroy();
    }

    private buildUrls(): string[] {
        if (this.urls && this.urls.length) {
            return this.urls.map(url => resolveMediaUrl(url)).filter(url => !!url);
        }
        return resolveDirectoryImageUrls(
            {fileList: this.fileList, fidStr: this.fidStr},
            id => this.sysAttachmentService.getReadAttachmentUrl(id)
        );
    }
}
