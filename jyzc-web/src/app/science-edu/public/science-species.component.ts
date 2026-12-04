import {Component, ElementRef, HostListener, OnDestroy, OnInit, TemplateRef, ViewChild} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {NzModalRef, NzModalService} from 'ng-zorro-antd/modal';
import {Subscription} from 'rxjs';
import Viewer from 'viewerjs';
import {SysAttachmentService} from '../../sys-attachment/sys-attachment.service';
import {resolveDirectoryImageUrls} from '../../biology/shared/directory-image/directory-image.util';
import {ScienceEduNav} from './science-edu-nav';
import {ScienceSpeciesDetail, ScienceSpeciesService, ScienceTaxonNode} from './science-species.service';

@Component({
    selector: 'science-species',
    templateUrl: './science-species.component.html'
})
export class ScienceSpeciesComponent implements OnInit, OnDestroy {

    @ViewChild('imageGallery') imageGallery?: ElementRef<HTMLUListElement>;
    @ViewChild('videoPreviewTpl', {static: true}) videoPreviewTpl: TemplateRef<void>;

    kind = 'plant';
    tree: ScienceTaxonNode[] = [];
    detail: ScienceSpeciesDetail;
    images: string[] = [];
    videos: string[] = [];
    open = new Set<string>();
    activeId = '';
    treeOpen = false;
    loading = false;
    previewUrl = '';
    private imageViewer: Viewer | null = null;
    private videoModal: NzModalRef | null = null;
    private sub: Subscription;

    constructor(private route: ActivatedRoute,
                private nav: ScienceEduNav,
                private speciesService: ScienceSpeciesService,
                private attachmentService: SysAttachmentService,
                private modal: NzModalService) {
    }

    ngOnInit(): void {
        this.sub = this.route.paramMap.subscribe(params => {
            this.kind = params.get('kind') === 'estate' ? 'estate' : 'staff';
            this.detail = null;
            this.activeId = '';
            this.open = new Set<string>();
            this.treeOpen = false;
            this.loadTree();
        });
    }

    ngOnDestroy(): void {
        if (this.sub) {
            this.sub.unsubscribe();
        }
        this.closePreview();
    }

    isOpen(key: string): boolean {
        return this.open.has(key);
    }

    toggle(key: string): void {
        if (this.open.has(key)) {
            this.open.delete(key);
        } else {
            this.open.add(key);
        }
    }

    select(node: ScienceTaxonNode): void {
        if (!node?.id) {
            return;
        }
        this.activeId = node.id;
        this.treeOpen = false;
        this.loadDetail(node.id);
    }

    crumb(): string[] {
        const path = [];
        this.findPath(this.tree, this.activeId, path);
        return path.slice(0, -1);
    }

    get title(): string {
        return this.kind === 'estate' ? '楼盘名录' : '人员名录';
    }

    get catalogLabel(): string {
        return this.kind === 'estate' ? '按状态' : '按岗位';
    }

    get unitLabel(): string {
        return this.kind === 'estate' ? '个楼盘' : '人';
    }

    home(): void {
        this.nav.home();
    }

    leafCount(nodes: ScienceTaxonNode[]): number {
        let count = 0;
        for (const node of nodes || []) {
            count += node.children && node.children.length ? this.leafCount(node.children) : 1;
        }
        return count;
    }

    warnTag(tag: string): boolean {
        return /濒危|国家/.test(tag || '');
    }

    openLight(index: number): void {
        const gallery = this.imageGallery?.nativeElement;
        if (!gallery || !this.images.length) {
            return;
        }
        this.destroyImageViewer();
        this.imageViewer = new Viewer(gallery, {
            toolbar: {
                zoomOut: true,
                zoomIn: true,
                reset: true,
                prev: true,
                next: true,
                rotateLeft: true,
                rotateRight: true
            },
            navbar: this.images.length > 1,
            title: false,
            button: true,
            backdrop: true,
            loop: false,
            zIndex: 10000,
            initialViewIndex: index,
            hidden: () => this.destroyImageViewer()
        });
        this.imageViewer.show();
    }

    openVideo(url: string): void {
        if (!url) {
            return;
        }
        if (this.videoModal) {
            this.videoModal.close();
        }
        this.previewUrl = url;
        this.videoModal = this.modal.create({
            nzTitle: this.detail?.name || '视频预览',
            nzContent: this.videoPreviewTpl,
            nzFooter: null,
            nzWidth: 860,
            nzCentered: true,
            nzMaskClosable: true,
            nzZIndex: 10000
        });
    }

    @HostListener('document:keydown', ['$event'])
    onKey(event: KeyboardEvent): void {
        if (event.key === 'Escape') {
            this.treeOpen = false;
        }
    }

    private closePreview(): void {
        this.destroyImageViewer();
        if (this.videoModal) {
            this.videoModal.close();
            this.videoModal = null;
        }
    }

    private destroyImageViewer(): void {
        const current = this.imageViewer;
        this.imageViewer = null;
        if (current) {
            current.destroy();
        }
    }

    private loadTree(): void {
        this.loading = true;
        this.speciesService.tree(this.kind).subscribe(res => {
            this.loading = false;
            this.tree = res?.message || [];
            const first = this.firstLeaf(this.tree, '');
            if (first) {
                first.keys.forEach(key => this.open.add(key));
                this.select(first.node);
            }
        }, () => {
            this.loading = false;
            this.tree = [];
        });
    }

    private loadDetail(id: string): void {
        this.speciesService.detail(this.kind, id).subscribe(res => {
            this.detail = res?.message;
            this.closePreview();
            const read = (fileId: string) => this.attachmentService.getReadAttachmentUrl(fileId);
            this.images = this.detail ? resolveDirectoryImageUrls(this.detail, read) : [];
            this.videos = this.detail ? resolveDirectoryImageUrls({
                fileList: this.detail.videoList,
                fidStr: this.detail.videoFidStr
            }, read) : [];
        });
    }

    private firstLeaf(nodes: ScienceTaxonNode[], parent: string): { node: ScienceTaxonNode; keys: string[] } | null {
        for (let i = 0; i < (nodes || []).length; i++) {
            const node = nodes[i];
            const key = parent ? `${parent}-${i}` : `${i}`;
            if (node.children && node.children.length) {
                const found = this.firstLeaf(node.children, key);
                if (found) {
                    return {node: found.node, keys: [key].concat(found.keys)};
                }
            } else if (node.id) {
                return {node, keys: []};
            }
        }
        return null;
    }

    private findPath(nodes: ScienceTaxonNode[], id: string, acc: string[]): boolean {
        for (const node of nodes || []) {
            if (node.id === id && !(node.children && node.children.length)) {
                acc.push(node.name);
                return true;
            }
            if (node.children && node.children.length && this.findPath(node.children, id, acc)) {
                acc.unshift(node.name);
                return true;
            }
        }
        return false;
    }
}
