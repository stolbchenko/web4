import { XR_VALUES, Y_MIN, Y_MAX } from './constants';

export function parseNumber(raw: string): number | null {
    if (raw == null) return null;
    const normalized = raw.trim().replace(',', '.');
    if (normalized.length === 0) return null;
    const val = Number(normalized);
    return Number.isFinite(val) ? val : null;
}

export function validateY(y: number): boolean {
    return y > Y_MIN && y < Y_MAX;
}

export function validateXR(v: number): boolean {
    return XR_VALUES.includes(v);
}

