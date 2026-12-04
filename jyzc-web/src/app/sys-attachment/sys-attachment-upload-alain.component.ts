import {
    AfterViewInit,
    ChangeDetectorRef,
    Component,
    ElementRef,
    Inject,
    Injector,
    OnDestroy,
    OnInit,
    TemplateRef,
    ViewChild
} from '@angular/core';
import {ControlUIWidget, SFComponent, SFItemComponent} from '@delon/form';
import {SysAttachmentService} from './sys-attachment.service';
import {Observable} from 'rxjs';
import {SysAttachmentUploadSchema} from './sys-attachment-upload-schema';
import {SysAttachment} from './sys-attachment';
import {NzUploadChangeParam, NzUploadFile, NzUploadXHRArgs} from "ng-zorro-antd/upload";
import {BaseAttachmentService} from './base-attachment.service';
import {ReturnForm} from "@hy/base/core";
import {DatePipe} from '@angular/common';
import {HttpClient, HttpEvent, HttpEventType, HttpRequest, HttpResponse} from '@angular/common/http';
import {NzModalRef, NzModalService} from 'ng-zorro-antd/modal';
import SparkMD5 from 'spark-md5';
import Viewer from 'viewerjs';

@Component({
    selector: 'sys-attachment-upload',
    templateUrl: './sys-attachment-upload-alain.component.html',
    providers: [DatePipe]
})
export class SysAttachmentUploadAlainComponent extends ControlUIWidget<SysAttachmentUploadSchema> implements OnInit, AfterViewInit, OnDestroy {
    /* 用于注册小部件 KEY 值 */
    static readonly KEY = 'sys-attachment-upload';
    res: any;
    fileList: NzUploadFile[] = [];
    btnType = '';

    @ViewChild('attachmentList', {static: true})
    attachmentListContainer: ElementRef<HTMLElement>;

    @ViewChild('videoPreviewTpl', {static: true})
    videoPreviewTpl: TemplateRef<void>;

    progressValue: { [key: string]: number } = {};
    requestCountValue: { [key: string]: number } = {};
    fileUrl = null;
    setintervalArr: any[] = [];
    private imageViewer: Viewer | null = null;
    private imageViewerHost: HTMLElement | null = null;
    private videoModal: NzModalRef | null = null;

    constructor(
        private datePipe: DatePipe,
        private http: HttpClient,
        @Inject(SysAttachmentService) private sysAttachmentService: SysAttachmentService,
        @Inject(ChangeDetectorRef) public override readonly cd: ChangeDetectorRef,
        @Inject(Injector) public override readonly injector: Injector,
        private modal: NzModalService,
        @Inject(SFItemComponent) public override readonly sfItemComp?: SFItemComponent,
        @Inject(SFComponent) public override readonly sfComp?: SFComponent) {
        super(cd, injector, sfItemComp, sfComp);
    }

    ngOnInit(): void {
        this.ui.baseAttachmentParam = this.ui.baseAttachmentParam || {};
        this.ui.nzShowUploadList = this.ui.nzShowUploadList ?? true;
        if (this.ui) {
            this.ui.filter = this.ui.filter == null ? [] : this.ui.filter;
        }
    }


    override ngAfterViewInit() {
    }

    ngOnDestroy(): void {
        // 清除页面定時器
        this.setintervalArr.map(timer => {
            if (timer) {
                clearInterval(timer);
            }
        })
        this.destroyImageViewer();
        if (this.videoModal) {
            this.videoModal.close();
            this.videoModal = null;
        }
    }


    override reset(_value: any): void {
        if (_value) {
            this.updateFileList(_value);
        }
    }

    updateFileList(_value: string) {

        const fileList = [] as NzUploadFile[];
        const ids = _value.split(',');
        let obs: Observable<ReturnForm<SysAttachment[]>>;
        if (this.ui.baseAttachmentService) {
            obs = this.ui.baseAttachmentService.getAttachments(ids, this.ui.baseAttachmentParam);
        } else if (this.sysAttachmentService && this.ui.baseAttachmentServiceUrl) {
            obs = this.sysAttachmentService.getAttachments2(this.ui.baseAttachmentServiceUrl, ids, this.ui.baseAttachmentParam)
        } else {
            obs = this.sysAttachmentService.getAttachments(ids)
        }
        if (obs) {
            obs.subscribe(
                result => {
                    if (result.success) {
                        for (const file of result.message) {
                            if (file) {
                                const uploadFile = this.convertToUploadFile(file);
                                if (uploadFile.name) {
                                    this.progressValue[uploadFile.name] = 100;
                                }
                                fileList.push(uploadFile);
                            }
                        }
                    }
                    this.fileList = fileList;
                    this.cd.detectChanges();
                }
            );
        }
    }

    get showUploadTrigger(): boolean {
        if (this.ui?.allowReplace) {
            return true;
        }
        return !!this.ui?.multiple || this.fileList.length === 0;
    }

    change(param: NzUploadChangeParam) {
        if (this.ui.change) {
            this.ui.change(param);
        }
        if (param.type === 'success') {
            this.keepLatestFile(param);
            this.cd.detectChanges();
            const values = this.getValueStr();
            this.setValue(values);
        }
    }

    private keepLatestFile(param: NzUploadChangeParam): void {
        if (!this.ui?.allowReplace || this.ui.multiple || this.fileList.length <= 1) {
            return;
        }
        const latest = this.fileList.find(item => item.uid === param.file?.uid) || this.fileList[this.fileList.length - 1];
        this.fileList = latest ? [latest] : [];
    }

    getValueStr(): string {
        let values = [];
        for (let j = 0; j < this.fileList.length; j++) {
            const file = this.fileList[j];
            const attachment = this.resolveAttachment(file);
            if (attachment?.id) {
                values.push(attachment.id);
            }
        }
        return values.join(",");
    }

    customRequest2(item: NzUploadXHRArgs) {
        // 获取唯一标识  时间戳+文件大小
        const uuid = Date.now() + '-' + item.file.size;
        // 设置进度为0
        this.progressValue[item.file.name] = 0;
        // 设置同时请求次数为0
        this.requestCountValue[item.file.name] = 0;
        // 上传时间
        const uploadDate = this.datePipe.transform(Date.now(), 'yyyyMMddHHmmss');
        // 文件
        const file = item.file;
        // 文件总大小
        const size = file.size;
        // 分片大小 默认为10M
        const shardSize = (this.ui['shardSize'] ? this.ui['shardSize'] : 10) * 1024 * 1024;
        // 获取分片总块数
        const shardTotalNum = Math.max(1, Math.ceil(size / shardSize));
        // 小文件走普通上传，避免分片进度到 100% 时 response 还没回写
        if (shardTotalNum <= 1 && !this.ui['openDisconnectUpload']) {
            this.customRequest(item);
            return;
        }
        // 判断是否开启断点续传功能
        if (this.ui['openDisconnectUpload']) {
            const that = this;
            // 获取文件的md5
            this.getFileMD5(file, that).then((filemd5) => {
                filemd5 = filemd5 + '_' + file.name;
                // 获取文件已经上传完的分片
                that.sysAttachmentService.getUploadShardFinished(filemd5).subscribe(
                    result => {
                        if (result.success) {
                            const shardFinished = result.message ? result.message : [];
                            // 获取已上传进度
                            if (shardFinished && shardFinished.length > 0) {
                                for (let i = 0; i < shardFinished.length; i++) {
                                    // 计算单个分片上传的百分比
                                    const shardPercent = (1 / shardTotalNum * 100);
                                    that.progressValue[item.file.name + '_' + shardFinished[i]] = shardPercent;
                                }
                                const progress = (shardFinished.length / shardTotalNum * 100).toFixed(2);
                                that.progressValue[item.file.name] = Number(progress);
                                that.cd.detectChanges();
                            }
                            // 获取需要上传的分片
                            let uploadShardArr = [];
                            for (let i = 1; i <= shardTotalNum; i++) {
                                if (!shardFinished.includes(i)) {
                                    uploadShardArr.push(i);
                                }
                            }
                            // uploadShardArr.splice(10);
                            // uploadShardArr.splice(1,1);
                            // uploadShardArr.splice(3,1);
                            // 设置循环定時器
                            const timer = setInterval(function () {
                                // 上传分片
                                uploadShardArr = that.upload(file, size, shardSize, shardTotalNum, uploadDate, uuid, uploadShardArr, filemd5, item, timer);
                            }.bind(this), 1000)
                            this.setintervalArr.push(timer);
                        }
                    })
            })

        } else {
            // 获取需要上传的分片
            let uploadShardArr = [];
            for (let i = 1; i <= shardTotalNum; i++) {
                uploadShardArr.push(i);
            }
            // 设置循环定時器
            const timer = setInterval(function () {
                // console.info(uploadShardArr);
                // 上传分片
                uploadShardArr = this.upload(file, size, shardSize, shardTotalNum, uploadDate, uuid, uploadShardArr, null, item, timer);
                // console.info(uploadShardArr);
            }.bind(this), 1 * 1000)
            this.setintervalArr.push(timer);
        }
    }

    customRequest(item: NzUploadXHRArgs) {
        const formData = new FormData();
        formData.append('file', item.file as any);
        if (item.file.name) {
            formData.append('name', item.file.name as any);
        }
        // 名录视频走整文件上传。这个接口不合并分片，进度要在传输过程中回写，否则条一直是 0%。
        const uploadUrl = this.ui?.['reportUploadProgress'] ? this.wholeFileUploadUrl() : null;
        if (uploadUrl) {
            const req = new HttpRequest('POST', uploadUrl, formData, {
                reportProgress: true
            });
            return this.http.request(req).subscribe({
                next: (event: HttpEvent<any>) => {
                    if (event && event.type === HttpEventType.UploadProgress && event.total > 0) {
                        const percent = event.loaded / event.total * 100;
                        this.progressValue[item.file.name] = Math.min(Number(percent.toFixed(2)), 99);
                        this.cd.detectChanges();
                        return;
                    }
                    if (!this.isUploadResponseEvent(event)) {
                        return;
                    }
                    this.applyUploadSuccess(item, this.parseUploadResult(event));
                },
                error: err => {
                    if (item.onError) {
                        item.onError(err, item.file);
                    }
                }
            });
        }
        let obs: Observable<ReturnForm<SysAttachment>>;
        if (this.ui.baseAttachmentService) {
            obs = this.ui.baseAttachmentService.uploadAttachment(formData, this.ui.baseAttachmentParam);
        } else if (this.sysAttachmentService && this.ui.baseAttachmentServiceUrl) {
            obs = this.sysAttachmentService.uploadAttachment2(this.ui.baseAttachmentServiceUrl, formData, this.ui.baseAttachmentParam)
        } else {
            obs = this.sysAttachmentService.uploadAttachment(formData)
        }
        return obs.subscribe({
            next: result => this.applyUploadSuccess(item, result),
            error: err => {
                if (item.onError) {
                    item.onError(err, item.file);
                }
            }
        });
    }

    private wholeFileUploadUrl(): string | null {
        const service = this.ui?.baseAttachmentService as { url?: string } | undefined;
        if (service?.url) {
            return `${service.url}/uploadAttachment`;
        }
        return null;
    }

    private applyUploadSuccess(item: NzUploadXHRArgs, result: any): void {
        const sysAttachment = this.extractUploadedAttachment(result);
        if (!sysAttachment) {
            return;
        }
        const uploadFile = this.convertToUploadFile(sysAttachment);
        uploadFile.size = item.file.size;
        if (!uploadFile.type) {
            uploadFile.type = item.file.type;
        }
        this.progressValue[item.file.name] = 100;
        item.onSuccess(sysAttachment, uploadFile, result);
        this.cd.detectChanges();
    }

    /**
     * 获取上传参数
     * @param file 文件
     * @param size 文件总大小
     * @param shardSize 分片大小
     * @param shardTotalNum 分片总块数
     * @param uploadDate 上传时间
     * @param uuid 唯一标识  时间戳+文件大小
     * @param uploadShardArr 需要上传的分片
     * @param fileMd5 文件md5
     * @param item NzUploadXHRArgs
     * @param timer 循环定時器
     */
    upload(file, size, shardSize, shardTotalNum, uploadDate, uuid, uploadShardArr: number[], fileMd5, item, timer) {
        // 限制并发请求数量  默认10次
        const maxRequestSize = this.ui['maxRequestSize'] ? this.ui['maxRequestSize'] : 10;
        // 断点续传有效期  默认为24h
        const disconnectValidity = this.ui['disconnectValidity'] ? this.ui['disconnectValidity'] : 24;
        // 需要上传的分片
        let uploadShardArrTemp = [];
        uploadShardArrTemp = uploadShardArrTemp.concat(uploadShardArr);
        // 上传分片
        for (let j = 0; j < uploadShardArrTemp.length; j++) {
            // 同时请求次数
            let count = this.requestCountValue[file.name];
            if (count >= maxRequestSize) {
                break; // 停止发送请求
            }
            // 请求计数加一
            count++;
            this.requestCountValue[item.file.name] = count;
            // 第几块分片
            const i = uploadShardArrTemp[j];
            // 获取上传参数
            const formData = this.getFormData(file, i, size, shardSize, shardTotalNum, uploadDate, uuid, fileMd5, disconnectValidity);
            // 删除已上传的分片
            uploadShardArr = uploadShardArr.filter(item => item !== i);


            let uploadAttachmentPath: string;
            if (this.ui.baseAttachmentService) {
                if (this.ui.baseAttachmentService['url']) {
                    uploadAttachmentPath = this.ui.baseAttachmentService['url'] + '/uploadAttachment';
                }

            } else if (this.sysAttachmentService && this.ui.baseAttachmentServiceUrl) {
                uploadAttachmentPath = this.sysAttachmentService.getUploadAttachmentPath2(this.ui.baseAttachmentServiceUrl)
            } else {
                uploadAttachmentPath = this.sysAttachmentService.getUploadAttachmentPath()
            }

            // 创造请求对象
            // reportProgress 告诉 HttpClient 监听并返回XHR progress events事件.
            const req = new HttpRequest('POST', uploadAttachmentPath, formData, {
                reportProgress: true
            });
            this.http.request(req).subscribe({
                next: (event: HttpEvent<{}>) => {
                if (event && event.type === HttpEventType.UploadProgress) {
                    if (event.total > 0) {
                        // 计算单个分片上传的百分比
                        const shardPercent = (event.loaded / event.total / shardTotalNum * 100);
                        // console.info('单个分片上传的百分比: ' + shardPercent);
                        this.progressValue[item.file.name + '_' + i] = shardPercent;
                        // 计算总进度
                        let totalPercent = 0;
                        for (let i = 1; i <= shardTotalNum; i++) {
                            totalPercent = totalPercent + (this.progressValue[item.file.name + '_' + i] ? this.progressValue[item.file.name + '_' + i] : 0);
                        }
                        // 传输进度到 100% 时 Response 往往还没回来，预览依赖 file.response，先封顶 99
                        this.progressValue[item.file.name] = Math.min(Number(totalPercent.toFixed(2)), 99);
                        this.cd.detectChanges();
                        console.info('分片数：' + i + '  现进度: ' + totalPercent);
                    }
                }
                if (this.isUploadResponseEvent(event)) {
                    // 请求计数减一
                    count--;
                    this.requestCountValue[item.file.name] = count;
                    const result = this.parseUploadResult(event);
                    const sysAttachment = this.extractUploadedAttachment(result);
                    if (sysAttachment) {
                            const uploadFile = this.convertToUploadFile(sysAttachment);
                            uploadFile.size = item.file.size;
                            if (!uploadFile.type) {
                                uploadFile.type = item.file.type;
                            }
                            this.progressValue[item.file.name] = 100;
                            item.onSuccess(sysAttachment, uploadFile, result);
                            // 分片进度清零
                            for (let i = 1; i <= shardTotalNum; i++) {
                                this.progressValue[item.file.name + '_' + i] = 0;
                            }
                            // 循环定时器清除
                            clearInterval(timer);
                            this.cd.detectChanges();
                    }
                }
                },
                error: err => {
                    count--;
                    this.requestCountValue[item.file.name] = count;
                    if (item.onError) {
                        item.onError(err, item.file);
                    }
                }
            });
        }
        return uploadShardArr;
    }

    /**
     * 获取上传参数
     * @param file 文件
     * @param index 第几块分片
     * @param size 文件总大小
     * @param shardSize 分片大小
     * @param shardTotalNum 分片总块数
     * @param uploadDate 上传时间
     * @param fileMd5 文件md5
     * @param disconnectValidity 断点续传有效期
     */
    getFormData(file, index, size, shardSize, shardTotalNum, uploadDate, uuid, fileMd5, disconnectValidity) {
        // 设置上传参数
        const formData = new FormData();
        if (shardTotalNum === 1) {
            formData.append('file', file as any);
        } else {
            // 计算每一片的起始与结束位置
            const start = (index - 1) * shardSize;
            const end = Math.min(size, start + shardSize);
            // 按大小切割文件段
            const data = file.slice(start, end);
            formData.append('file', data as any);
        }
        // formData.append('file', data as any);
        formData.append('name', file.name as any);
        formData.append('shardNum', index); // 第几块分片
        formData.append('shardTotalNum', shardTotalNum as any); // 分片总块数
        formData.append('uploadDate', uploadDate as any); // 上传时间
        formData.append('uuid', uuid); // 唯一标识
        formData.append('disconnectValidity', disconnectValidity); // 断点续传有效期
        if (fileMd5 && fileMd5 !== 'null') {
            formData.append('fileMd5', fileMd5);
        }
        console.info('fileMd5-' + formData['fileMd5']);
        return formData;
    }

    isPreviewFile(fileType: string, fileName?: string){
        return this.isImageFile(fileType, fileName) || this.isVideoFile(fileType, fileName);
    }

    isImageFile(fileType: string, fileName?: string): boolean {
        return this.matchMedia(fileType, fileName, 'image', ['gif', 'png', 'jpeg', 'jpg', 'bmp', 'webp', 'svg']);
    }

    isVideoFile(fileType: string, fileName?: string): boolean {
        return this.matchMedia(fileType, fileName, 'video', ['mp4', 'webm', 'ogg', 'ogv', 'mov', 'avi', 'mkv', 'm4v']);
    }

    readyToPreview(file: NzUploadFile): boolean {
        return this.progressValue[file?.name] >= 100 && !!file?.response && this.isPreviewFile(this.fileTypeOf(file), file?.name);
    }

    showImageThumb(file: NzUploadFile): boolean {
        return this.readyToPreview(file) && this.isImageFile(this.fileTypeOf(file), file?.name);
    }

    showVideoThumb(file: NzUploadFile): boolean {
        return this.readyToPreview(file) && this.isVideoFile(this.fileTypeOf(file), file?.name);
    }

    private fileTypeOf(file: NzUploadFile): string {
        return file?.type || this.resolveAttachment(file)?.fileType || '';
    }

    private matchMedia(fileType: string, fileName: string, prefix: string, extensions: string[]): boolean {
        const type = (fileType || '').toLowerCase();
        if (type.startsWith(prefix + '/') || extensions.indexOf(type) >= 0) {
            return true;
        }
        const ext = ((fileName || '').split('.').pop() || '').toLowerCase();
        return extensions.indexOf(ext) >= 0;
    }

    /**
     * 分片上传进度到 100% 时，file.response 可能还没回写；接口也可能把附件包在 message 里。
     */
    resolveAttachment(fileOrResponse: NzUploadFile | SysAttachment | any): SysAttachment | null {
        if (!fileOrResponse) {
            return null;
        }
        const raw = fileOrResponse.response !== undefined ? fileOrResponse.response : fileOrResponse;
        return this.extractUploadedAttachment(raw) || (raw && raw.id ? raw : null);
    }

    isUploadResponseEvent(event: any): boolean {
        if (!event) {
            return false;
        }
        if (event instanceof HttpResponse) {
            return true;
        }
        if (event.type === HttpEventType.Response) {
            return true;
        }
        return event.type === undefined && !!(event.success !== undefined || event.id || event.message);
    }

    parseUploadResult(event: any): any {
        if (!event) {
            return null;
        }
        let body = event;
        if (event instanceof HttpResponse || event.type === HttpEventType.Response) {
            body = event.body;
        }
        if (typeof body === 'string') {
            try {
                body = JSON.parse(body);
            } catch {
                return null;
            }
        }
        return body;
    }

    extractUploadedAttachment(result: any): SysAttachment | null {
        if (!result || result.success === false) {
            return null;
        }
        if (result.id && result.success === undefined) {
            return result as SysAttachment;
        }
        const msg = result.message ?? result.data ?? result.result;
        if (msg && typeof msg === 'object' && !Array.isArray(msg) && msg.id) {
            return msg as SysAttachment;
        }
        return null;
    }


    //下载文件
    downloadFile(file: NzUploadFile) {
        const attachment = this.resolveAttachment(file);
        if (!attachment) {
            return;
        }
        const uploadFile = this.convertToUploadFile(attachment);
        const downloadElement = document.createElement('a');
        downloadElement.href = uploadFile.url;
        // downloadElement.download = fileName;
        document.body.appendChild(downloadElement);
        downloadElement.click();
        document.body.removeChild(downloadElement);
    }

    // 获取文件预览路径
    getShowFileUrl(file: NzUploadFile) {
        const attachment = this.resolveAttachment(file);
        if (!attachment) {
            return file?.url || file?.thumbUrl || '';
        }
        const uploadFile = this.convertToUploadFile(attachment);
        return uploadFile.url;
    }

    // 图片走 viewer，视频走和宣传素材一样的预览弹窗。表单本身也是弹层，预览挂到 body 上才不会被挡住。
    showPreviewFile(file: NzUploadFile) {
        const attachment = this.resolveAttachment(file);
        if (!attachment) {
            return;
        }
        const uploadFile = this.convertToUploadFile(attachment);
        const url = uploadFile.url;
        if (!url) {
            return;
        }
        const type = this.fileTypeOf(file);
        if (this.isVideoFile(type, file.name)) {
            this.openVideoPreview(url, file.name);
            return;
        }
        if (this.isImageFile(type, file.name)) {
            const urls = this.imagePreviewUrls();
            const list = urls.length ? urls : [url];
            this.openImageViewer(list, list.indexOf(url) >= 0 ? url : list[0]);
        }
    }

    private imagePreviewUrls(): string[] {
        const urls = [];
        for (const file of this.fileList) {
            if (!this.isImageFile(this.fileTypeOf(file), file.name)) {
                continue;
            }
            const attachment = this.resolveAttachment(file);
            const url = attachment ? this.convertToUploadFile(attachment).url : '';
            if (url) {
                urls.push(url);
            }
        }
        return urls;
    }

    private openImageViewer(urls: string[], current: string): void {
        this.destroyImageViewer();
        const host = document.createElement('ul');
        host.style.display = 'none';
        urls.forEach(item => {
            const li = document.createElement('li');
            const img = document.createElement('img');
            img.src = item;
            li.appendChild(img);
            host.appendChild(li);
        });
        document.body.appendChild(host);
        this.imageViewerHost = host;
        const start = Math.max(0, urls.indexOf(current));
        this.imageViewer = new Viewer(host, {
            toolbar: {
                zoomOut: true,
                zoomIn: true,
                reset: true,
                prev: true,
                next: true,
                rotateLeft: true,
                rotateRight: true
            },
            navbar: urls.length > 1,
            title: false,
            button: true,
            backdrop: true,
            loop: false,
            zIndex: 10000,
            initialViewIndex: start,
            hidden: () => this.destroyImageViewer()
        });
        this.imageViewer.show();
    }

    private destroyImageViewer(): void {
        const current = this.imageViewer;
        const host = this.imageViewerHost;
        this.imageViewer = null;
        this.imageViewerHost = null;
        if (current) {
            current.destroy();
        }
        if (host && host.parentNode) {
            host.parentNode.removeChild(host);
        }
    }

    private openVideoPreview(url: string, name?: string): void {
        if (this.videoModal) {
            this.videoModal.close();
        }
        this.fileUrl = url;
        this.videoModal = this.modal.create({
            nzTitle: name || '视频预览',
            nzContent: this.videoPreviewTpl,
            nzFooter: null,
            nzWidth: 860,
            nzCentered: true,
            nzMaskClosable: true,
            nzZIndex: 10000
        });
    }

    // 删除文件。先从列表拿掉，再把剩余附件 id 写回表单，否则保存时仍是原来的全部图片。
    removeFile(file: NzUploadFile) {
        this.fileList = this.fileList.filter(item => item.uid !== file.uid);
        this.setValue(this.getValueStr());
        this.cd.detectChanges();
    }

    customRemove(file: NzUploadFile): boolean | Observable<boolean> {
        return new Observable<boolean>(
            (subscriber) => {
                subscriber.next(true);
                subscriber.complete();
                setTimeout(() => this.setValue(this.getValueStr()));
            }
        );
    }

    handlePreview(file: NzUploadFile) {
        if (file.response!.picture) {
        } else {
            window.open(file.url);
        }
    };

    convertToUploadFile(sysAttachment: SysAttachment): NzUploadFile {
        if (!sysAttachment || !sysAttachment.id) {
            return {
                uid: '-1',
                name: '',
                status: 'uploading'
            } as NzUploadFile;
        }
        let attachmentUrl: string;
        if (this.ui.baseAttachmentService) {
            attachmentUrl = this.ui.baseAttachmentService.getReadAttachmentUrl(sysAttachment.id, this.ui.baseAttachmentParam);
        } else if (this.sysAttachmentService && this.ui.baseAttachmentServiceUrl) {
            attachmentUrl = this.sysAttachmentService.getReadAttachmentUrl2(this.ui.baseAttachmentServiceUrl, sysAttachment.id, this.ui.baseAttachmentParam)
        } else {
            attachmentUrl = this.sysAttachmentService.getReadAttachmentUrl(sysAttachment.id)
        }
        let obj = {
            uid: sysAttachment.id,
            size: 0,
            name: sysAttachment.fileName,
            type: sysAttachment['fileType'],
            url: attachmentUrl,
            response: sysAttachment,
            percent: 100,
            status: 'success',
            message: '上传成功'
        } as NzUploadFile;


        if (sysAttachment.picture) {
            let thumbUrl: string;
            if (this.ui.baseAttachmentService) {
                thumbUrl = this.ui.baseAttachmentService.getReadAttachmentThumbUrl(sysAttachment.id, this.ui.baseAttachmentParam);
            } else if (this.sysAttachmentService && this.ui.baseAttachmentServiceUrl) {
                thumbUrl = this.sysAttachmentService.getReadAttachmentThumbUrl2(this.ui.baseAttachmentServiceUrl, sysAttachment.id, this.ui.baseAttachmentParam)
            } else {
                thumbUrl = this.sysAttachmentService.getReadAttachmentThumbUrl(sysAttachment.id)
            }
            obj.thumbUrl = thumbUrl;
        } else {
            obj.thumbUrl = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEYAAABGCAYAAABxLuKEAAADt0lEQVR4Xu3bvWsUQRQA8PcWklRaiKIIgoIQMIWNEDRN0hkRUq3s7F6hwcpe28RW/AtEyRG4nYmrTRQFGy+gooWdEcFCG0XQSi0scvNkwp1slt27m7vdlRnmyrvZj/fbN583i+A+uQLoXPIFHExBZjiYMmAYY4ellKcR8VzdVdDzvK9SymdCiM91XFsrYxhj9wHAr+PGiq6BiJfiOE6qvgddGKr6hoY5fx04RsIovKpxjIWpGmdcmDYR3Rwm/TXKzCPiSqa8alNy27aqMmdsGM75gkbQA4sGQbCahSGiBUS8VieOMTBCiHa/XrHszDEKRqVbXTjGwdSFYyRMHTjGwlSNYzRMlTjGw1SFYwVMFTjWwJSNYxXMAJy2zijdOph+OJzzoeMdumD3gtn1GK2nMHCiBAB5cyUAaA9zbE6Z+fR3NsKM6LL3MNNhlhHxXikSmZOYDjOLiK8dTI5AFEWnpJR3AeBsmUBGZ0xZEIyx5wBgT+PrYMoSKDiP8RnDGDvoed40Ec1IKT0A+DA5OflxfX39yzh2xsIoEAC4DgA3CgAeTk1NNZrN5p9RgIyEiaLoopTyNgBMDwoaEc/Ecfx2ULns78bBNBqNk51OZwsAjmoEe4hz/kOjvFo0N6tXCsPwCREt9oIkopcAcAsR36jviGhWVS9EnEtBbHLOl6yF6Q7ctlMBFk5Cs0/c87yZVqv1flgcozImDEOfiNRWkt0PEc0JIV7lBRtF0ZyU8kXvN90/1IyCyS4p7Ozs7EuS5HdRFjDG/i1zqP/IhRCrVmaMCioIgt1heqfT2U6S5HsfFDVPSmfTMud8zVoYjcDeAcBMr7yU8sLGxsZTjePN6pX6Beb7/oGJiYlFIrqamQBqrxQa1cb0Q2GMXQEAtdfmWLYcES0JITaHzRZVzgoYxth5AMitJrq9UQ/PFhiu2uVMRjzyPO9Oq9V6rJMptsHsaShHzZI0oC0Zk4bRbmjzMsoKGDXwSwenM5DrMw6yp7sepS2xHsb3/SMqyCRJvpUBZEVVCsNwjYguKxBEbMZxrMY0Y32MhwmC4DgifkorENGJcd8yMR5GgYRh+JOI9nUz5lccx/vHShdbRr5BEKwg4u6WeCJ64HqlcdOiz/FWVKUqfBxMgaqDcTB6Fc5ljMsYwzKmglf/9AQKSnffkvtvG4dKCaKuk9S51ayumEq5joMpYKwMJr08UMojrPEkussZWlvmVRyMscLXfGuMU+tSRLSlOzHVhtG6I4MLO5ii7t7gh1rprbuMKeD9C/fRQnR1xUV+AAAAAElFTkSuQmCC'
        }
        return obj;
    }

    /**
     * 获取文件的md5
     * file  文件
     */
    async getFileMD5(file, that) {
        // const value;
        const size = file.size; // 总大小
        if (size >= 500 * 1024 * 1024) {
            // 如果文件大于500m 则采用计算部分md5
            return that.getFileMD5Part(file, that);
        } else {
            // 如果文件小于于500m 则采用计算文件全部md5
            return that.getFileMD5ALL(file, that);
        }
    }

    numberToArrayBuffer(value) {
        const view = new DataView(new ArrayBuffer(16));
        for (let index = 15; index >= 0; --index) {
            view.setUint8(index, value % 256);
            value = value >> 8;
        }
        return view.buffer;
    }

    /**
     *  获取文件部分md5
     *  规则： 当文件大于500M时，取前100M和后100M 加上文件大小、修改时间 生成md5
     */
    getFileMD5Part(file, that) {
        const returnForm = new Promise((resolve, reject) => {
            const fileReader = new FileReader(); // 分块读取文件对象
            // file的slice方法，注意它的兼容性，在不同浏览器的写法不同
            // const blobSlice = File.prototype.mozSlice || File.prototype.webkitSlice || File.prototype.slice;
            const blobSlice = File.prototype.slice;
            const chunkSize = 50 * 1024 * 1024; // 分块大小
            const chunks = Math.ceil(file.size / chunkSize); // 总块数
            let currentChunk = 0; // 当前块数
            // const spark = new SparkMD5(); // 获取MD5对象
            const spark = new SparkMD5.ArrayBuffer();
            fileReader.onload = e => {
                // 数据加载完毕事件
                spark.append(e.target['result']);
                currentChunk++;
                const progress = `${Math.ceil((currentChunk / chunks) * 100)}%`;
                // for (let i = 0 ; i < that.fileMessages.length ; i ++) {
                //     if (that.fileMessages[i]['fileName'] === file['name']) {
                //         that.fileMessages[i] = {
                //             fileName : file['name'],
                //             progress : progress,
                //             show: true
                //         };
                //         break;
                //     }
                // }
                console.log('读取文件' + file['name'], progress);
                if (currentChunk < chunks) {
                    loadNext(); // 读取下一块数据
                } else {
                    // 如果是最后一块  则加上文件大小 和 文件最后修改时间
                    if (currentChunk === chunks) {
                        spark.append(that.numberToArrayBuffer(file.size));
                        spark.append(that.numberToArrayBuffer(file.lastModified));
                    }
                    const fileMd5 = spark.end(); // 得到文件MD5值
                    console.log(fileMd5);
                    // for (let i = 0 ; i < that.fileMessages.length ; i ++) {
                    //     if (that.fileMessages[i]['fileName'] === file['name']) {
                    //         that.fileMessages[i] = {
                    //             fileName : file['name'],
                    //             progress : progress,
                    //             show: false
                    //         };
                    //         break;
                    //     }
                    // }
                    resolve(fileMd5);
                }
            };
            fileReader.onerror = e => {
                reject(e);
            };

            function loadNext() {
                // 只取前两块 和 最后两块
                if (currentChunk === 0 || currentChunk === 1 || currentChunk === (chunks - 2) || currentChunk === (chunks - 1)) {
                    const start = currentChunk * chunkSize;
                    const end = start + chunkSize >= file.size ? file.size : start + chunkSize;
                    // 根据开始和结束位置，切割文件
                    const b = blobSlice.call(file, start, end);
                    fileReader.readAsArrayBuffer(b); // ie，chrome，firefox等主流浏览器兼容此方法
                } else {
                    currentChunk++;
                    loadNext(); // 读取下一块数据
                }
            }

            loadNext();
        });
        if (returnForm) {
            return returnForm;
        }
        return null;
    }

    getFileMD5ALL(file, that) {
        const returnForm = new Promise((resolve, reject) => {
            const fileReader = new FileReader(); // 分块读取文件对象
            // file的slice方法，注意它的兼容性，在不同浏览器的写法不同
            // const blobSlice = File.prototype.mozSlice || File.prototype.webkitSlice || File.prototype.slice;
            const blobSlice = File.prototype.slice;
            const chunkSize = 50 * 1024 * 1024; // 分块大小
            const chunks = Math.ceil(file.size / chunkSize); // 总块数
            let currentChunk = 0; // 当前块数
            // const spark = new SparkMD5(); // 获取MD5对象
            const spark = new SparkMD5.ArrayBuffer();
            fileReader.onload = e => {
                // 数据加载完毕事件
                spark.append(e.target['result']);
                currentChunk++;
                const progress = `${Math.ceil((currentChunk / chunks) * 100)}%`;
                // for (let i = 0 ; i < that.fileMessages.length ; i ++) {
                //     if (that.fileMessages[i]['fileName'] === file['name']) {
                //         that.fileMessages[i] = {
                //             fileName : file['name'],
                //             progress : progress,
                //             show: true
                //         };
                //         break;
                //     }
                // }
                console.log('读取文件' + file['name'], progress);
                if (currentChunk < chunks) {
                    loadNext(); // 读取下一块数据
                } else {
                    const fileMd5 = spark.end(); // 得到文件MD5值
                    console.log(fileMd5);
                    // for (let i = 0 ; i < that.fileMessages.length ; i ++) {
                    //     if (that.fileMessages[i]['fileName'] === file['name']) {
                    //         that.fileMessages[i] = {
                    //             fileName : file['name'],
                    //             progress : progress,
                    //             show: false
                    //         };
                    //         break;
                    //     }
                    // }
                    resolve(fileMd5);
                }
            };
            fileReader.onerror = e => {
                reject(e);
            };

            function loadNext() {
                const start = currentChunk * chunkSize;
                const end = start + chunkSize >= file.size ? file.size : start + chunkSize;
                // 根据开始和结束位置，切割文件
                const b = blobSlice.call(file, start, end);
                // readAsBinaryString ie浏览器不兼容此方法
                // fileReader.readAsBinaryString(blobSlice.call(file, start, end));
                fileReader.readAsArrayBuffer(b); // ie，chrome，firefox等主流浏览器兼容此方法
            }

            loadNext();
        });
        if (returnForm) {
            return returnForm;
        }
        return null;
    }

    updateParam(baseParam) {
        this.ui.baseAttachmentParam = baseParam;
        this.updateFileList(this.value);
    }
}
