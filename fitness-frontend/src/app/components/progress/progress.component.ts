import { Component, OnInit } from '@angular/core';
import { ProgressService } from 'src/app/services/progress.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-progress',
  templateUrl: './progress.component.html',
  styleUrls: ['./progress.component.scss']
})
export class ProgressComponent implements OnInit {

  summary: any = null;  // { avgBurned, avgConsumed, weightChange, bmi, avgDeficitSurplus }
  chartData: any[] = []; // for weight/calories chart
  period: 'week' | 'month' = 'week'; // default

  isLoading = false;

  constructor(
    private progressService: ProgressService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadProgress();
  }

  loadProgress(): void {
    this.isLoading = true;

    // Load summary
    this.progressService.getSummary(this.period).subscribe({
      next: (data) => {
        this.summary = data;
        console.log('Progress summary:', this.summary);
      },
      error: (err) => {
        console.error('Summary failed:', err);
        this.snackBar.open('Failed to load summary', 'Close', { duration: 4000 });
      }
    });

    // Load chart data (example: weight over time)
    this.progressService.getChartData('weight').subscribe({
      next: (data) => {
        this.chartData = data;
        console.log('Weight chart data:', this.chartData);
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Chart failed:', err);
        this.isLoading = false;
        this.snackBar.open('Failed to load chart', 'Close', { duration: 4000 });
      }
    });
  }

  changePeriod(newPeriod: 'week' | 'month'): void {
    this.period = newPeriod;
    this.loadProgress();
  }
}