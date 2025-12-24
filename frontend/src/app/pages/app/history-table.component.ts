import { Component, Input, Output, EventEmitter } from '@angular/core';
import { HitResponse } from '../../core/api.service';
import { NgFor, NgIf, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-history-table',
  standalone: true,
  imports: [NgFor, NgIf, DatePipe, FormsModule],
  templateUrl: './history-table.component.html',
  styleUrls: ['./history-table.component.scss']
})
export class HistoryTableComponent {
  @Input() points: HitResponse[] = [];
  @Input() currentUsername: string | null = null;
  @Output() editPoint = new EventEmitter<{ id: number; x: string; y: string }>();

  editingId: number | null = null;
  editX = '';
  editY = '';

  startEdit(point: HitResponse) {
    if (point.username !== this.currentUsername) return;
    this.editingId = point.id;
    this.editX = point.x;
    this.editY = point.y;
  }

  cancelEdit() {
    this.editingId = null;
  }

  saveEdit() {
    if (this.editingId === null) return;
    this.editPoint.emit({ id: this.editingId, x: this.editX, y: this.editY });
    this.editingId = null;
  }

  isOwner(point: HitResponse): boolean {
    return point.username === this.currentUsername;
  }
}
