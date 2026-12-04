import {Component, OnDestroy} from '@angular/core';
import {ScienceEduNav} from './science-edu-nav';
import {ScienceEduUi} from './science-edu-ui.service';
import {
    ScienceExamItem,
    ScienceExamResult,
    ScienceQuestionPublic,
    ScienceQuestionService
} from '../question-admin/science-question.service';

type ExamPhase = 'idle' | 'answering' | 'result';

@Component({
    selector: 'science-exam',
    templateUrl: './science-exam.component.html'
})
export class ScienceExamComponent implements OnDestroy {

    phase: ExamPhase = 'idle';
    list: ScienceQuestionPublic[] = [];
    index = 0;
    answers: { [id: string]: number } = {};
    result: ScienceExamResult;
    loading = false;
    tip = '';
    shaking = false;
    ringLength = +(2 * Math.PI * 54).toFixed(1);
    ringOffset = +(2 * Math.PI * 54).toFixed(1);
    usedMs = 0;
    private startedAt = 0;
    private asking = false;

    constructor(private nav: ScienceEduNav,
                private ui: ScienceEduUi,
                private questionService: ScienceQuestionService) {
        this.nav.holdBrowserBack = () => {
            if (this.phase !== 'answering') {
                return false;
            }
            this.leave();
            return true;
        };
    }

    ngOnDestroy(): void {
        this.nav.holdBrowserBack = null;
    }

    get question(): ScienceQuestionPublic {
        return this.list[this.index];
    }

    get progress(): number {
        return this.list.length ? ((this.index + 1) / this.list.length) * 100 : 0;
    }

    get tipText(): string {
        if (!this.question?.id || this.answers[this.question.id] === undefined) {
            return '请选择一个答案后继续';
        }
        return '已选择，可以继续';
    }

    get percent(): number {
        const full = this.result?.fullScore || 0;
        if (!full) {
            return 0;
        }
        return Math.round((this.result.score || 0) / full * 100);
    }

    get level(): { title: string; desc: string; color: string } {
        const score = this.percent;
        if (score >= 90) {
            return {title: '很扎实', desc: '这套业务知识你几乎都掌握了。', color: '#2E7D32'};
        }
        if (score >= 70) {
            return {title: '继续保持', desc: '大部分已经会了。翻开错题看看讲解，下次会更稳。', color: '#2E7D32'};
        }
        if (score >= 50) {
            return {title: '再过一遍', desc: '答对了一半以上。剩下的题目回到常用知识里对一下。', color: '#C87F0A'};
        }
        return {title: '再来一次', desc: '先看常用知识，再回来做这套题。', color: '#C87F0A'};
    }

    get durationText(): string {
        const seconds = Math.round(this.usedMs / 1000);
        return `${Math.floor(seconds / 60)} 分 ${this.pad(seconds % 60)} 秒`;
    }

    start(): void {
        this.loading = true;
        this.tip = '';
        this.questionService.draw(10).subscribe(res => {
            this.loading = false;
            const list = res?.message || [];
            if (!list.length) {
                this.phase = 'idle';
                this.tip = '题库里还没有启用的题目';
                return;
            }
            this.list = list;
            this.answers = {};
            this.index = 0;
            this.result = null;
            this.startedAt = Date.now();
            this.phase = 'answering';
            this.scrollTop();
        }, () => {
            this.loading = false;
            this.phase = 'idle';
            this.tip = '抽题失败，请稍后再试';
        });
    }

    choose(option: number): void {
        if (this.question?.id) {
            this.answers[this.question.id] = option;
        }
    }

    chosen(option: number): boolean {
        return !!this.question?.id && this.answers[this.question.id] === option;
    }

    next(): void {
        if (!this.hasAnswer()) {
            this.warnMissing();
            return;
        }
        if (this.index < this.list.length - 1) {
            this.index += 1;
            this.scrollTop();
        }
    }

    prev(): void {
        if (this.index > 0) {
            this.index -= 1;
        }
    }

    submit(): void {
        if (!this.hasAnswer()) {
            this.warnMissing();
            return;
        }
        this.ui.confirm({
            title: '确认提交答卷吗？',
            desc: '提交后就能看到本次得分和每道题的讲解，交卷后不能修改答案。',
            ok: '提交并查看得分',
            cancel: '再检查一下'
        }).then(ok => {
            if (!ok) {
                return;
            }
            const payload = this.list
                .filter(item => !!item.id)
                .map(item => ({id: item.id, selected: this.answers[item.id]}));
            this.loading = true;
            this.questionService.grade(payload).subscribe(res => {
                this.loading = false;
                this.usedMs = Date.now() - this.startedAt;
                this.result = res?.message;
                this.phase = 'result';
                this.ringOffset = this.ringLength;
                setTimeout(() => {
                    this.ringOffset = +(this.ringLength - this.ringLength * (this.percent / 100)).toFixed(1);
                }, 40);
                this.scrollTop();
            }, () => {
                this.loading = false;
                this.ui.toast('判分失败，请稍后再试');
            });
        });
    }

    again(): void {
        this.start();
    }

    home(): void {
        this.nav.home();
    }

    leave(): void {
        if (this.phase !== 'answering') {
            this.home();
            return;
        }
        if (this.asking) {
            return;
        }
        this.asking = true;
        this.ui.confirm({
            title: '要退出答题吗？',
            desc: '退出后本次作答不会保存，需要重新开始。',
            ok: '退出',
            cancel: '继续答题'
        }).then(ok => {
            this.asking = false;
            if (ok) {
                this.phase = 'idle';
                this.list = [];
                this.answers = {};
                this.home();
            }
        });
    }

    media(fileId?: string): string {
        return fileId ? this.questionService.getReadAttachmentUrl(fileId) : '';
    }

    options(item: { optionA?: string; optionB?: string; optionC?: string; optionD?: string }): string[] {
        return [item?.optionA, item?.optionB, item?.optionC, item?.optionD];
    }

    optionText(item: ScienceExamItem, index: number): string {
        return this.options(item)[index] || '';
    }

    letter(index: number): string {
        return ['A', 'B', 'C', 'D'][index] || '';
    }

    pad(value: number): string {
        return value < 10 ? '0' + value : String(value);
    }

    private hasAnswer(): boolean {
        return !!this.question?.id && this.answers[this.question.id] !== undefined;
    }

    private warnMissing(): void {
        this.ui.toast('请先选择一个答案');
        this.shaking = true;
        setTimeout(() => this.shaking = false, 420);
    }

    private scrollTop(): void {
        const pane = document.querySelector('science-edu-shell .se');
        if (pane) {
            pane.scrollTo({top: 0, behavior: 'smooth'});
        }
    }
}
