import {Component, OnInit} from '@angular/core';
import {SalesKnowledge, ScienceKnowledgeService} from './science-knowledge.service';
import {ScienceEduNav} from './science-edu-nav';

interface KnowledgeBlock {
    type: 'h' | 'p';
    text: string;
}

@Component({
    selector: 'science-knowledge',
    templateUrl: './science-knowledge.component.html'
})
export class ScienceKnowledgeComponent implements OnInit {

    notes: SalesKnowledge[] = [];
    activePath = '';
    title = '';
    blocks: KnowledgeBlock[] = [];
    loading = false;

    constructor(private nav: ScienceEduNav,
                private knowledgeService: ScienceKnowledgeService) {
    }

    ngOnInit(): void {
        this.knowledgeService.listNotes().subscribe(res => {
            this.notes = res?.message || [];
            if (this.notes.length) {
                this.open(this.notes[0]);
            }
        });
    }

    home(): void {
        this.nav.home();
    }

    open(note: SalesKnowledge): void {
        if (!note?.path) {
            return;
        }
        this.activePath = note.path;
        this.loading = true;
        this.knowledgeService.detail(note.path).subscribe(res => {
            this.loading = false;
            const item = res?.message;
            this.title = item?.title || note.title || '';
            this.blocks = this.toBlocks(item?.content || '');
        }, () => {
            this.loading = false;
            this.blocks = [];
        });
    }

    private toBlocks(content: string): KnowledgeBlock[] {
        return content.split(/\r?\n/).map(line => line.trimEnd()).filter(line => line.trim()).map(line => {
            if (/^#{1,3}\s+/.test(line.trim())) {
                return {type: 'h' as const, text: line.trim().replace(/^#{1,3}\s+/, '')};
            }
            return {type: 'p' as const, text: line.trim()};
        });
    }
}
