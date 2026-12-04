import {Component, ViewChild} from '@angular/core';
import {SFButton, SFDateWidgetSchema, SFSchema} from '@delon/form';
import {STColumn, STData} from '@delon/abc/st';
import {BaseService} from '@hy/base/core';
import {BaseGridComponent} from '@hy/base/grid';
import {
    parsePromoBlocks,
    SCIENCE_PROMO_CATEGORIES,
    SCIENCE_PROMO_STATUSES,
    SciencePromo,
    SciencePromoBlock,
    SciencePromoSearch,
    SciencePromoService
} from './science-promo.service';

@Component({
    selector: 'science-promo-admin',
    templateUrl: './science-promo-admin.component.html',
    styleUrls: ['./science-promo-admin.component.less'],
    providers: [
        {
            provide: BaseService,
            useClass: SciencePromoService
        }
    ]
})
export class SciencePromoAdminComponent {

    @ViewChild(BaseGridComponent)
    grid?: BaseGridComponent;

    categories = SCIENCE_PROMO_CATEGORIES;
    statuses = SCIENCE_PROMO_STATUSES;
    saving = false;
    editing = false;
    message = '';

    form: SciencePromo = this.emptyForm();
    blocks: SciencePromoBlock[] = [];

    columns: STColumn[] = [
        {title: '', type: 'checkbox', index: 'id', width: '5%'},
        {title: '标题', index: 'title', width: '20%', className: 'text-center word-wrap'},
        {title: '栏目', index: 'category', width: '10%', className: 'text-center word-wrap'},
        {title: '来源', index: 'source', width: '10%', className: 'text-center word-wrap'},
        {title: '日期', index: 'publishDate', width: '10%', className: 'text-center word-wrap'},
        {
            title: '置顶',
            index: 'topFlag',
            width: '8%',
            className: 'text-center word-wrap',
            format: (item: STData) => item['topFlag'] === 0 ? '是' : '否'
        },
        {title: '状态', index: 'status', width: '10%', className: 'text-center word-wrap'},
        {title: '简介', index: 'summary', width: '17%', className: 'text-center word-wrap'}
    ];

    schema: SFSchema = {properties: {}};

    searchForm: SciencePromoSearch = {
        deleteFlag: false
    };

    searchFormButton: SFButton = {
        search: '',
        reset: '重置'
    };

    searchFormSchema: SFSchema = {
        properties: {
            title: {type: 'string', title: '主标题'},
            category: {
                type: 'string',
                title: '栏目',
                enum: SCIENCE_PROMO_CATEGORIES.map(item => ({label: item, value: item})),
                ui: {widget: 'select'}
            },
            status: {
                type: 'string',
                title: '状态',
                enum: SCIENCE_PROMO_STATUSES.map(item => ({label: item, value: item})),
                ui: {widget: 'select'}
            },
            publishDateStart: {
                type: 'string',
                title: '发布日期',
                ui: {widget: 'date', end: 'publishDateEnd', format: 'yyyy-MM-dd'} as SFDateWidgetSchema
            },
            publishDateEnd: {
                type: 'string',
                ui: {widget: 'date', end: 'publishDateEnd', format: 'yyyy-MM-dd'} as SFDateWidgetSchema
            }
        }
    };

    constructor(private promoService: SciencePromoService) {
    }

    searchFormCommitWrapper = (value: STData): STData => {
        return {
            ...value,
            publishDateStart: this.asDate(value['publishDateStart']),
            publishDateEnd: this.asDate(value['publishDateEnd'])
        };
    };

    onDetail(event: { record?: SciencePromo; detailPanelType?: string }): void {
        if (event?.detailPanelType === 'modify' && event.record) {
            this.edit(event.record);
        } else {
            this.create();
        }
        this.editing = true;
    }

    create(): void {
        this.form = this.emptyForm();
        this.blocks = [{type: 'p', text: ''}];
        this.message = '';
        this.saving = false;
    }

    edit(row: SciencePromo): void {
        this.form = {...row, deleteFlag: false};
        this.blocks = parsePromoBlocks(row.content);
        if (!this.blocks.length) {
            this.blocks.push({type: 'p', text: ''});
        }
        this.message = '';
        this.saving = false;
    }

    cancel(): void {
        this.editing = false;
        this.grid?.detailClose(false);
    }

    addBlock(type: SciencePromoBlock['type']): void {
        this.blocks.push({type, text: '', fileId: '', caption: ''});
    }

    removeBlock(index: number): void {
        this.blocks.splice(index, 1);
    }

    moveBlock(index: number, step: number): void {
        const target = index + step;
        if (target < 0 || target >= this.blocks.length) {
            return;
        }
        const [item] = this.blocks.splice(index, 1);
        this.blocks.splice(target, 0, item);
    }

    onCover(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files && input.files[0];
        if (!file) {
            return;
        }
        this.upload(file, id => this.form.coverFile = id);
        input.value = '';
    }

    onBlockImage(event: Event, block: SciencePromoBlock): void {
        const input = event.target as HTMLInputElement;
        const file = input.files && input.files[0];
        if (!file) {
            return;
        }
        this.upload(file, id => block.fileId = id);
        input.value = '';
    }

    coverUrl(): string {
        return this.form.coverFile ? this.promoService.getReadAttachmentUrl(this.form.coverFile) : '';
    }

    blockUrl(block: SciencePromoBlock): string {
        return block.fileId ? this.promoService.getReadAttachmentUrl(block.fileId) : '';
    }

    save(): void {
        if (!this.form.title || !this.form.title.trim()) {
            this.message = '请填写主标题';
            return;
        }
        if (!this.form.category) {
            this.message = '请选择栏目';
            return;
        }
        const blocks = this.blocks.filter(block => {
            if (block.type === 'img') {
                return !!block.fileId;
            }
            return !!(block.text && block.text.trim());
        });
        this.saving = true;
        this.message = '';
        const payload: SciencePromo = {
            ...this.form,
            title: this.form.title.trim(),
            topFlag: this.form.topFlag === 0 ? 0 : 1,
            content: JSON.stringify(blocks),
            deleteFlag: false
        };
        this.promoService.commit(payload).subscribe(res => {
            this.saving = false;
            if (!res?.success) {
                this.message = res?.errorMessage || '保存失败';
                return;
            }
            this.editing = false;
            this.grid?.detailClose(true);
        }, () => {
            this.saving = false;
            this.message = '保存失败';
        });
    }

    private upload(file: File, done: (id: string) => void): void {
        const data = new FormData();
        data.append('file', file);
        this.promoService.uploadAttachment(data).subscribe(res => {
            const id = res?.message?.id;
            if (id) {
                done(id);
            } else {
                this.message = '上传失败';
            }
        }, () => this.message = '上传失败');
    }

    private asDate(value: unknown): string | undefined {
        if (!value) {
            return undefined;
        }
        if (typeof value === 'string') {
            return value.slice(0, 10);
        }
        if (value instanceof Date && !Number.isNaN(value.getTime())) {
            const month = `${value.getMonth() + 1}`.padStart(2, '0');
            const day = `${value.getDate()}`.padStart(2, '0');
            return `${value.getFullYear()}-${month}-${day}`;
        }
        return undefined;
    }

    private emptyForm(): SciencePromo {
        return {
            title: '',
            subtitle: '',
            summary: '',
            category: '科普文章',
            status: '草稿',
            publishDate: '',
            source: '',
            publisher: '',
            topFlag: 1,
            coverFile: ''
        };
    }
}
