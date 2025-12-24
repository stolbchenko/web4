import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { HitResponse } from '../../core/api.service';
import { NgFor, NgIf } from '@angular/common';

interface PointResult {
  r: string;
  hit: boolean;
}

interface GroupedPoint {
  x: string;
  y: string;
  points: HitResponse[];
  results: PointResult[];
  hasHit: boolean;    
  hasMiss: boolean;
  usernames: string[];
}

interface AreaGeometry {
  r: number;
  quarterArcPath: string;
  trianglePoints: string;
  rectX: number;
  rectY: number;
  rectWidth: number;
  rectHeight: number;
  color: string;
  transform: string;
}

interface AxisTick {
  value: number;
  label: string;
}

@Component({
  selector: 'app-canvas',
  standalone: true,
  imports: [NgFor, NgIf],
  templateUrl: './canvas.component.html',
  styleUrls: ['./canvas.component.scss']
})
export class CanvasComponent implements OnChanges {
  @Input() radius: string = '1'; 
  @Input() selectedRadii: number[] = [1]; 
  @Input() points: HitResponse[] = [];
  @Output() pointClick = new EventEmitter<{ x: number; y: number }>();

  maxR = 1;
  viewBox = '-2.5 -2.5 5 5';
  transformValue = '';
  groupedPoints: GroupedPoint[] = [];
  areas: AreaGeometry[] = [];
  axisTicks: AxisTick[] = [];
  axisLabelTransform = '';
  
  tooltipVisible = false;
  tooltipX = 0;
  tooltipY = 0;
  tooltipHeader = '';
  tooltipResults: PointResult[] = [];
  tooltipUsernames: string[] = [];
  
  private colors = [
    'rgba(220, 38, 38, 0.5)',   
    'rgba(234, 179, 8, 0.5)',   
    'rgba(34, 197, 94, 0.5)',   
    'rgba(59, 130, 246, 0.5)',  
    'rgba(168, 85, 247, 0.5)',  
    'rgba(16, 185, 129, 0.5)',  
    'rgba(244, 114, 182, 0.5)', 
    'rgba(234, 88, 12, 0.5)',   
    'rgba(99, 102, 241, 0.5)',  
  ];

  ngOnChanges(): void {
    this.updateGeometry();
    this.groupPoints();
  }

  groupPoints() {
    const groups = new Map<string, HitResponse[]>();
    
    for (const point of this.points) {
      const key = `${Number(point.x)}_${Number(point.y)}`;
      if (!groups.has(key)) {
        groups.set(key, []);
      }
      groups.get(key)!.push(point);
    }

    this.groupedPoints = Array.from(groups.entries()).map(([key, pts]) => {
      const results: PointResult[] = pts.map(p => ({ r: p.r, hit: p.hit }))
        .sort((a, b) => Number(a.r) - Number(b.r));
      
      const hasHit = pts.some(p => p.hit);
      const hasMiss = pts.some(p => !p.hit);
      
      // Собираем уникальных пользователей
      const uniqueUsernames = [...new Set(pts.map(p => p.username))].filter(u => u);
      
      return {
        x: pts[0].x,
        y: pts[0].y,
        points: pts,
        results,
        hasHit,
        hasMiss,
        usernames: uniqueUsernames
      };
    });
  }

  updateGeometry() {
    if (!this.selectedRadii || this.selectedRadii.length === 0) {
      this.areas = [];
      this.axisTicks = [];
      return;
    }
    
    const absRadii = this.selectedRadii.map(Math.abs);
    const maxAbsR = Math.max(...absRadii);
    this.maxR = maxAbsR > 0 ? maxAbsR : 1;
    
    this.transformValue = 'scale(1, -1)';
    
    this.axisLabelTransform = 'scale(1,-1)';

    const h = this.maxR / 2;
    this.axisTicks = [
      { value: -this.maxR, label: '-R' },
      { value: -h,         label: '-R/2' },
      { value:  h,         label: 'R/2' },
      { value:  this.maxR, label: 'R' },
    ];

   
    const sorted = [...this.selectedRadii].sort((a, b) => Math.abs(b) - Math.abs(a));
    
    this.areas = sorted.map((r, idx) => {
      const absR = Math.abs(r);
      const isNegative = r < 0;
      
      const transform = isNegative ? 'scale(-1,-1)' : '';
      return this.createAreaGeometry(absR, this.colors[idx % this.colors.length], transform);
    });
  }

  private createAreaGeometry(r: number, color: string, transform: string): AreaGeometry {
    const h = r / 2;
    
    return {
      r,
       
      quarterArcPath: `M 0 0 L 0 ${-h} A ${h} ${h} 0 0 1 ${h} 0 Z`,
     
      trianglePoints: `${h},0 0,0 0,${r}`,
     
      rectX: -h,
      rectY: -r,
      rectWidth: h,
      rectHeight: r,
      color,
      transform
    };
  }

  onClick(evt: MouseEvent) {
    const svg = evt.currentTarget as SVGSVGElement;
    const pt = svg.createSVGPoint();
    pt.x = evt.clientX;
    pt.y = evt.clientY;
    const ctm = svg.getScreenCTM();
    if (!ctm) return;
    const p = pt.matrixTransform(ctm.inverse());
    this.pointClick.emit({ x: +p.x.toFixed(4), y: +(-p.y).toFixed(4) });
  }

  onPointHover(evt: MouseEvent, group: GroupedPoint) {
    this.tooltipHeader = `Точек: ${group.points.length}  (${group.x}, ${group.y})`;
    this.tooltipResults = group.results;
    this.tooltipUsernames = group.usernames;
    this.tooltipX = evt.clientX + 10;
    this.tooltipY = evt.clientY + 10;
    this.tooltipVisible = true;
  }

  onPointLeave() {
    this.tooltipVisible = false;
  }
}
