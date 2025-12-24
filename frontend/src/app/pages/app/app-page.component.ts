import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { ApiService, HitRequest, HitResponse } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { PointFormComponent } from './point-form.component';
import { CanvasComponent } from './canvas.component';
import { HistoryTableComponent } from './history-table.component';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-page',
  standalone: true,
  imports: [PointFormComponent, CanvasComponent, HistoryTableComponent, NgIf],
  templateUrl: './app-page.component.html',
  styleUrls: ['./app-page.component.scss']
})
export class AppPageComponent implements OnInit, OnDestroy {
  points: HitResponse[] = [];
  displayedPoints: HitResponse[] = [];
  radius = '1';
  selectedRadii: number[] = [1];
  error = '';
  currentUsername: string | null = null;
  private refreshInterval: any;

  constructor(private api: ApiService, private auth: AuthService, private router: Router) {}

  ngOnInit() {
    this.currentUsername = this.auth.getUsername();
    this.reload();
    // Автообновление каждые 3 секунды
    this.refreshInterval = setInterval(() => this.reload(), 3000);
  }

  ngOnDestroy() {
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval);
    }
  }

  reload() {
        this.api.listHits().subscribe({
          next: res => { this.points = res; this.updateDisplayed(); },
          error: err => this.error = err.error?.message || 'Ошибка загрузки истории'
        });
  }

  onSubmitPoint(req: HitRequest) {
    this.radius = req.r;
    this.api.addHit(req).subscribe({
      next: res => { this.points = [res, ...this.points]; this.updateDisplayed(); },
      error: err => this.error = err.error?.message || 'Ошибка отправки точки'
    });
  }

  onRadiusChange(r: string) {
    this.radius = r;
    this.updateDisplayed();
  }

  onRadiiChange(radii: number[]) {
    this.selectedRadii = radii.length > 0 ? radii : [1];
    const maxR = Math.max(...this.selectedRadii.map(Math.abs));
    this.radius = maxR.toString();
    this.updateDisplayed();
  }

  onCanvasClick(pt: { x: number; y: number }) {
    for (const r of this.selectedRadii) {
      const req: HitRequest = { x: pt.x.toString(), y: pt.y.toString(), r: r.toString() };
      this.api.addHit(req).subscribe({
        next: res => { this.points = [res, ...this.points]; this.updateDisplayed(); },
        error: err => this.error = err.error?.message || 'Ошибка отправки точки'
      });
    }
  }

  clearMyPoints() {
    this.api.deleteMyHits().subscribe({
      next: () => { this.reload(); },
      error: err => this.error = err.error?.message || 'Ошибка очистки точек'
    });
  }

  onEditPoint(event: { id: number; x: string; y: string }) {
    this.api.updateHit(event.id, { x: event.x, y: event.y }).subscribe({
      next: () => this.reload(),
      error: err => this.error = err.error?.message || 'Ошибка редактирования'
    });
  }

  logout() {
    this.auth.clear();
    this.api.logout().subscribe({ complete: () => {} });
    this.router.navigate(['/login']);
  }

  private updateDisplayed() {
    this.displayedPoints = this.points.filter(p => 
      this.selectedRadii.includes(Number(p.r))
    );
  }
}

