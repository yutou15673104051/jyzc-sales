import {Observable, Subscription} from 'rxjs';
import {SFSchemaEnumType, SFUISchemaItem} from '@delon/form';
import {UploadFilter} from "ng-zorro-antd/upload";
import {NzUploadFile, NzUploadXHRArgs, NzUploadChangeParam} from "ng-zorro-antd/upload";
import {NzShowUploadList} from "ng-zorro-antd/upload/interface";
import {BaseAttachmentService} from "./base-attachment.service";

export interface SysAttachmentUploadSchema extends SFUISchemaItem {
    /**
     * 异步数据源
     */
    asyncData?: () => Observable<SFSchemaEnumType[]>;
    /**
     * 上传类型，默认：`select`
     */
    type?: 'select' | 'drag';
    /**
     * 按钮文本，默认：`点击上传`
     */
    text?: string;
    /**
     * 接受上传的文件类型, 详见 [input accept Attribute](https://developer.mozilla.org/en-US/docs/Web/HTML/Element/input#attr-accept)
     */
    accept?: string;
    /**
     * 限制单次最多上传数量，`multiple` 打开时有效；`0` 表示不限，默认：`0`
     */
    limit?: number;
    /**
     * 自定义过滤器
     */
    filter?: UploadFilter[];
    /**
     * 文件列表
     */
    fileList?: NzUploadFile[];
    /**
     * 限制文件大小，单位：KB；`0` 表示不限，默认：`0`
     */
    fileSize?: number;
    /**
     * 限制文件类型，例如：`image/png,image/jpeg,image/gif,image/bmp`
     */
    fileType?: string;
    /**
     * 是否展示列表, 可设为一个对象，用于单独设定 `showPreviewIcon` 和 `showRemoveIcon`，默认：`true`
     */
    showUploadList?: boolean | NzShowUploadList;
    /**
     * 是否支持多选文件，`IE10+` 支持。开启后按住 `ctrl` 可选择多个文件，默认：`false`
     */
    multiple?: boolean;
    /**
     * 发到后台的文件参数名，默认：`file`
     */
    name?: string;
    /**
     * 上传所需参数或返回上传参数的方法
     */
    data?: {} | ((file: NzUploadFile) => {});
    /**
     * 上传请求时是否携带 cookie，默认：`false`
     */
    withCredentials?: boolean;
    /**
     * 支持上传文件夹（[caniuse](https://caniuse.com/#feat=input-file-directory)），默认：`false`
     */
    directory?: boolean;
    /**
     * 点击打开文件对话框，默认：`true`
     */
    openFileDialogOnClick?: boolean;
    /**
     * 上传文件之前的钩子，参数为上传的文件，若返回 `false` 则停止上传
     */
    beforeUpload?: (file: NzUploadFile, fileList: NzUploadFile[]) => boolean | Observable<boolean>;
    /**
     * 通过覆盖默认的上传行为，可以自定义自己的上传实现
     */
    customRequest?: (item: NzUploadXHRArgs) => Subscription;
    /**
     * 点击移除文件时的回调，返回值为 `false` 时不移除
     */
    remove?: (file: NzUploadFile) => boolean | Observable<boolean>;
    /**
     * 点击文件链接或预览图标时的回调
     */
    preview?: (file: NzUploadFile) => void;
    /**
     * 上传文件改变时的状态
     */
    change?: (args: NzUploadChangeParam) => void;
    /**
     * 限制上传文件数量，超过数量隐藏上传按钮
     */
    limitFileCount?: number;

    /**
     * 单文件时仍保留上传按钮，新文件会替换当前文件
     */
    allowReplace?: boolean;

    /**
     * 对应的service
     */
    baseAttachmentService?: BaseAttachmentService;

    /**
     * 对应的service的url
     */
    baseAttachmentServiceUrl?: string;

    /**
     * 附带的参数
     */
    baseAttachmentParam?: { [key: string]: any };

    /**
     * 是否展示列表
     */
    nzShowUploadList?: NzShowUploadList | boolean;

    /**
     * 设置分片大小  默认为10M
     */
    shardSize?: number ;

    /**
     * 是否开启断点续传功能  默认为false
     */
    openDisconnectUpload?: boolean ;

    /**
     * 断点续传有效期  默认为24h
     */
    disconnectValidity?: number ;

    /**
     * 限制并发请求数量  默认为10次
     */
    maxRequestSize?: number ;
}
