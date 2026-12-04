import {
    AfterViewInit,
    Component,
    ElementRef,
    EventEmitter,
    Inject,
    Input,
    OnChanges,
    OnDestroy,
    OnInit,
    Output,
    Renderer2,
    SimpleChanges,
    ViewChild
} from '@angular/core';
import {CommonModule, DOCUMENT, NgClass, NgIf, NgStyle} from '@angular/common';
import {PopupConfig} from '@hy/base/popup';
import {NzIconModule} from "ng-zorro-antd/icon";
import {NzGridModule} from "ng-zorro-antd/grid";

@Component({
    standalone: true,
    imports: [
        CommonModule,
        NzIconModule,
        NzGridModule,
        NgClass,
        NgStyle,
        NgIf
    ],
    selector: 'common-panel',
    templateUrl: './common-panel.component.html'
})
export class CommonPanelComponent implements OnInit, AfterViewInit, OnDestroy, OnChanges {
    /**
     * 高度
     */
    @Input()
    bodyMaxHeight: string;
    /**
     * 高度
     */
    @Input()
    bodyHeight: string;

    @Input()
    size?: 'small' | 'default' = 'default';

    @Input()
    useDrag = false;

    @Input()
    skin = '';

    /**
     * 标题
     */
    @Input() title = '';

    @Input() showPopupFooter = false;

    @Input() hasPadding = true;

    @Input() showReturnButton = false;

    @Input()
    showMin = true;

    @Input()
    showMax = false;

    @Input()
    showClose = false;

    @Input()
    showBody = true;

    /**
     * 是否发送到body
     */
    @Input()
    sendToBody = false;

    @Input()
    panelStyle: any;

    @Output() closeClick = new EventEmitter();

    @Output() returnClick = new EventEmitter();

    private modalTitleElementMouseDownUnListener: () => void;
    private modalTitleElementMouseUpUnListener: () => void;
    private bodyMouseUpUnListener: () => void;


    @ViewChild('popupHeader', {static: true})
    popupHeaderElement: ElementRef;

    outOfBounds: {
        top: boolean;
        right: boolean;
        bottom: boolean;
        left: boolean;
    } = {
        left: false,
        top: false,
        bottom: true,
        right: true
    };

    canMove = false;
    mouseDownX = 0;
    mouseDownY = 0;
    modalX = 0;
    modalY = 0;
    dragElementWidth = 0;
    dragElementHeight = 0;

    bodyStyle = {};

    parentElement: HTMLElement;


    updateBodyStyle() {
        const temp: {
            [key: string]: any;
        } = {
            padding: this.hasPadding ? '5px' : 0,
        };
        if (this.bodyMaxHeight) {
            temp['maxHeight'] = this.bodyMaxHeight;
            // temp.pointerEvents = 'all';
        } else if (this.bodyHeight) {
            temp['height'] = this.bodyHeight;
        }
        this.bodyStyle = temp;
    }

    constructor(private popupConfig: PopupConfig,
                private renderer2: Renderer2,
                private elementRef: ElementRef,
                @Inject(DOCUMENT) public document: Document) {
        this.renderer2.setStyle(this.elementRef.nativeElement, 'pointer-events', 'none');
    }


    closeBtn() {
        this.closeClick.emit();
    }

    ngOnInit() {
        this.updateBodyStyle();
    }

    ngAfterViewInit(): void {
        if (this.panelStyle) {
            for (let v in this.panelStyle) {
                this.renderer2.setStyle(this.elementRef.nativeElement, v, this.panelStyle[v]);
            }
        }

        this.updateDrag();

        this.parentElement = this.elementRef.nativeElement;
        if (this.sendToBody) {
            this.renderer2.appendChild(window.document.body, this.elementRef.nativeElement);
        }
    }

    ngOnDestroy(): void {
        this.cancelDragListen();

        if (this.sendToBody && this.parentElement) {
            try {
                this.renderer2.appendChild(this.parentElement, this.elementRef.nativeElement);
            } catch (e) {
                (this.elementRef.nativeElement as HTMLElement).remove();
            }

        }
    }

    updateDrag() {
        if (this.useDrag) {
            this.dragListen();
        } else {
            this.renderer2.removeClass(this.popupHeaderElement.nativeElement, 'drag');
            this.cancelDragListen();
        }
    }

    dragListen() {
        const modalTitleElement = this.popupHeaderElement.nativeElement;
        const modalElement = this.elementRef.nativeElement;
        this.renderer2.addClass(this.popupHeaderElement.nativeElement, 'drag');

        this.modalTitleElementMouseDownUnListener = this.modalTitleElementMouseDownUnListener || this.renderer2.listen(modalTitleElement, 'mousedown', function (event) {
            this.mouseDownX = event.clientX;
            this.mouseDownY = event.clientY;
            this.modalX = modalElement.offsetLeft;
            this.modalY = modalElement.offsetTop;
            this.dragElementWidth = modalElement.offsetWidth;
            this.dragElementHeight = modalElement.offsetHeight;
            this.renderer2.setStyle(modalElement, 'left', `${this.modalX}px`);
            this.renderer2.removeStyle(modalElement, 'right');
            this.renderer2.setStyle(modalElement, 'top', `${this.modalY}px`);
            this.renderer2.removeStyle(modalElement, 'bottom');
            this.canMove = true;
        }.bind(this));

        this.modalTitleElementMouseUpUnListener = this.modalTitleElementMouseUpUnListener || this.renderer2.listen(document.body, 'mouseup', function (event) {
            this.canMove = false;
        }.bind(this));

        this.bodyMouseUpUnListener = this.bodyMouseUpUnListener || this.renderer2.listen(document.body, 'mousemove', function (event) {
            if (this.canMove) {
                const moveX = event.clientX - this.mouseDownX;
                const moveY = event.clientY - this.mouseDownY;
                const newModalX = this.modalX + moveX;
                const newModalY = this.modalY + moveY;
                // 判断是否超出上方向
                // if (newModalY - this.dragElementHeight / 2 < 0) {
                //     return;
                // }
                // // 判断是否超出下方向
                // if (newModalY - this.dragElementHeight / 2 > (window.innerHeight - 100)) {
                //     return;
                // }
                //
                // // 判断是否超出左方向
                // if (newModalX + this.dragElementWidth / 2 < 200) {
                //     return;
                // }
                // // 判断是否超出右方向
                // if (newModalX - this.dragElementWidth / 2 > (window.innerWidth - 200)) {
                //     return;
                // }
                this.renderer2.setStyle(modalElement, 'left', `${newModalX}px`);
                this.renderer2.setStyle(modalElement, 'top', `${newModalY}px`);
            }
        }.bind(this));
    }

    cancelDragListen() {
        this.renderer2.removeClass(this.popupHeaderElement.nativeElement, 'drag');
        if (this.modalTitleElementMouseDownUnListener) {
            this.modalTitleElementMouseDownUnListener();
            this.modalTitleElementMouseDownUnListener = null;
        }
        if (this.modalTitleElementMouseUpUnListener) {
            this.modalTitleElementMouseUpUnListener();
            this.modalTitleElementMouseUpUnListener = null;
        }
        if (this.bodyMouseUpUnListener) {
            this.bodyMouseUpUnListener();
            this.bodyMouseUpUnListener = null;
        }
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes['userDrag'] && changes['userDrag'].firstChange) {
            this.updateDrag();
        }
        if (changes['bodyHeight'] || changes['bodyMaxHeight'] || changes['hasPadding']) {
            this.updateBodyStyle();
        }
    }


}
