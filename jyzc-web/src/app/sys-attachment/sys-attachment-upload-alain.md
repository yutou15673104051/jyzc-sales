# sys-attachment-upload

#### 描述

{**sys-attachment-upload使用说明**}
### SysAttachmentUploadAlainComponent

| 参数 | 说明 | 类型 | 默认值 |
|---|---|---|---|

### 组件属性和方法

| 名称                                                | 说明                                                                          |
|---------------------------------------------------|-----------------------------------------------------------------------------|
| KEY                                               | 小部件 KEY 值                                      | 
| fileList                                          | 一个 NzUploadFile 类型的数组，表示当前已上传的文件列表                                          | 
| gallery                                           | 一个 Viewer 实例，用于预览上传的图片                                                      |
| reset(_value: any)                                | 重置组件的值。如果传入的 _value 非空，则根据 _value 更新 fileList 并触发变更检测                       |
| change(param: NzUploadChangeParam)                | 处理文件上传状态改变的事件.如果上传成功，则更新 fileList 并触发变更检测                                   |
| getValueStr()                                     | 返回一个字符串，表示当前已上传文件的 ID 列表，用逗号分隔                                              |
| customRequest(item: NzUploadXHRArgs)              | 自定义文件上传请求的处理逻辑。这里使用 FormData 封装上传的文件，并通过 sysAttachmentService.upload 方法发送请求 |
| customRemove(file: NzUploadFile)                  | 自定义文件移除的处理逻辑。这里直接返回一个 Observable，表示移除操作总是成功的                                |
| handlePreview(file: NzUploadFile)                 | 处理文件预览的请求。如果文件有 picture 属性，则使用 Viewer 预览；否则，直接在新窗口中打开文件的 URL                |
| convertToUploadFile(sysAttachment: SysAttachment) | 将 SysAttachment 对象转换为 NzUploadFile 对象，以便在 fileList 中使用                      |

###  示例
```
<sys-attachment-upload
  [ui]="ui"
  (change)="change($event)"
  [value]="value"
  (valueChange)="valueChange($event)"
></sys-attachment-upload>
```
