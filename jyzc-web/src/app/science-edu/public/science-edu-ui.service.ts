import {Injectable} from '@angular/core';

export interface ScienceEduConfirm {
    title: string;
    desc: string;
    ok: string;
    cancel: string;
    resolve: (ok: boolean) => void;
}

@Injectable()
export class ScienceEduUi {

    toastText = '';
    modal: ScienceEduConfirm;
    private toastTimer: ReturnType<typeof setTimeout>;

    toast(message: string): void {
        this.toastText = message;
        clearTimeout(this.toastTimer);
        this.toastTimer = setTimeout(() => {
            this.toastText = '';
        }, 1800);
    }

    confirm(options: { title: string; desc: string; ok?: string; cancel?: string }): Promise<boolean> {
        return new Promise(resolve => {
            this.modal = {
                title: options.title,
                desc: options.desc,
                ok: options.ok || '确认',
                cancel: options.cancel || '取消',
                resolve
            };
        });
    }

    close(ok: boolean): void {
        const modal = this.modal;
        this.modal = null;
        if (modal) {
            modal.resolve(ok);
        }
    }
}
