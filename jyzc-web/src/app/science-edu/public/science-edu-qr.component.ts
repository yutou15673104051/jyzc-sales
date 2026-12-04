import {AfterViewInit, Component, ElementRef, ViewChild} from '@angular/core';
import * as QRCode from 'qrcode/lib/browser';
import {scienceEduPublicUrl} from '../science-edu';

@Component({
    selector: 'science-edu-qr',
    templateUrl: './science-edu-qr.component.html'
})
export class ScienceEduQrComponent implements AfterViewInit {

    @ViewChild('board')
    board: ElementRef<HTMLCanvasElement>;

    /** 手机、平板不展示，只在电脑浏览器显示 */
    desktop = ScienceEduQrComponent.isDesktopWeb();
    url = '';
    localOnly = false;
    ready = false;

    ngAfterViewInit(): void {
        if (!this.desktop || !this.board) {
            return;
        }
        this.url = scienceEduPublicUrl();
        const host = window.location.hostname;
        this.localOnly = host === 'localhost' || host === '127.0.0.1' || host === '::1';
        const canvas = this.board.nativeElement;
        QRCode.toCanvas(canvas, this.url, {
            width: 108,
            margin: 1,
            errorCorrectionLevel: 'M',
            color: {dark: '#1C2A22', light: '#FFFFFF'}
        }).then(() => {
            canvas.style.width = '108px';
            canvas.style.height = '108px';
            this.ready = true;
        }).catch(() => {
            this.ready = false;
        });
    }

    private static isDesktopWeb(): boolean {
        // 页面会改写 userAgent，不能靠它区分手机。触控主设备（手机、平板）不显示。
        const touchDevice = window.matchMedia('(hover: none), (pointer: coarse)').matches;
        if (touchDevice) {
            return false;
        }
        const nav = window.navigator;
        return !(nav.platform === 'MacIntel' && nav.maxTouchPoints > 1);
    }

    download(): void {
        if (!this.ready) {
            return;
        }
        const link = document.createElement('a');
        link.download = '科普宣传二维码.png';
        link.href = this.board.nativeElement.toDataURL('image/png');
        link.click();
    }
}
