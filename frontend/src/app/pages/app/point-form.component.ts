import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { XR_VALUES, Y_MIN, Y_MAX } from '../../shared/constants';
import { parseNumber, validateXR, validateY } from '../../shared/validators';
import { HitRequest } from '../../core/api.service';
import { NgFor, NgIf } from '@angular/common';

@Component({
  selector: 'app-point-form',
  standalone: true,
  imports: [FormsModule, NgFor, NgIf],
  templateUrl: './point-form.component.html',
  styleUrls: ['./point-form.component.scss']
})
export class PointFormComponent {
  @Output() submitPoint = new EventEmitter<HitRequest>();
  @Output() radiusChange = new EventEmitter<string>();
  @Output() radiiChange = new EventEmitter<number[]>();

  xrValues = XR_VALUES;
  selectedX: number[] = [0]; 
  selectedR: number[] = [1]; 
  y = '';
  error = '';
  errorY = '';

  toggleX(value: number) {
    const idx = this.selectedX.indexOf(value);
    if (idx >= 0) {
      this.selectedX.splice(idx, 1);
    } else {
      this.selectedX.push(value);
    }
  }

  isXSelected(value: number): boolean {
    return this.selectedX.includes(value);
  }

  toggleR(value: number) {
    const idx = this.selectedR.indexOf(value);
    if (idx >= 0) {
      this.selectedR.splice(idx, 1);
    } else {
      this.selectedR.push(value);
    }
    if (this.selectedR.length > 0) {
      this.radiiChange.emit([...this.selectedR]);
      const maxR = Math.max(...this.selectedR.map(Math.abs));
      this.radiusChange.emit(maxR.toString());
    }
  }

  isRSelected(value: number): boolean {
    return this.selectedR.includes(value);
  }

  submit() {
    this.error = '';
    this.errorY = '';

    const yNum = parseNumber(this.y);
    if (yNum === null || !validateY(yNum)) {
      this.errorY = `Y должно быть числом в диапазоне (${Y_MIN}; ${Y_MAX})`;
      return;
    }
    if (this.selectedX.length === 0) {
      this.error = 'Выберите хотя бы один X';
      return;
    }
    if (this.selectedR.length === 0) {
      this.error = 'Выберите хотя бы один R';
      return;
    }
  
    for (const x of this.selectedX) {
      for (const r of this.selectedR) {
        const req: HitRequest = { x: x.toString(), y: yNum.toString(), r: r.toString() };
    this.submitPoint.emit(req);
      }
    }
  }
}

