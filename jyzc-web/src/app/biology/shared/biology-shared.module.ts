import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {BiologyPlaceholderPanelComponent} from './placeholder-panel/placeholder-panel.component';
import {BiologyDirectoryImageComponent} from './directory-image/directory-image.component';

@NgModule({
    declarations: [BiologyPlaceholderPanelComponent, BiologyDirectoryImageComponent],
    imports: [CommonModule],
    exports: [BiologyPlaceholderPanelComponent, BiologyDirectoryImageComponent]
})
export class BiologySharedModule {
}
