import {Component, OnDestroy, OnInit} from '@angular/core'
import {CommonModule} from "@angular/common";

@Component({
    selector: 'loading',
    templateUrl: './loading.component.html',
    styleUrls: ['./loading.component.less'],
    standalone: true,
    imports: [CommonModule]
})
export class LoadingComponent implements OnInit, OnDestroy {

    progressBlocks: any[] = Array(36).fill(0);
    currentProgress: number = 0

    interval: any

    ngOnInit(): void {
        // 模拟进度条加载
        this.simulateProgress();
    }

    simulateProgress() {
        this.interval = setInterval(() => {
            if (this.currentProgress < this.progressBlocks.length) {
                this.currentProgress++;
            } else {
                this.currentProgress = 0
            }
        }, 100);
    }

    ngOnDestroy(): void {
        if (this.interval) {
            clearInterval(this.interval);
        }
    }

}
