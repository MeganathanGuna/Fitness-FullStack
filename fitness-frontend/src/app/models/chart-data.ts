// src/app/dto/chart-data.ts
export interface ChartData {
  date: string | Date;   // date can be string from backend or Date object
  value: number;
}