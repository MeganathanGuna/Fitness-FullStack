import { Component, OnInit } from '@angular/core';
import { WorkoutService } from 'src/app/services/workout.service';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface WorkoutLogRequest {
  activityType: string;
  durationMinutes: number;
  caloriesBurned?: number;
  logDate?: string;
  notes?: string;
}

export interface WorkoutLogResponse {
  id: number;
  activityType: string;
  durationMinutes: number;
  caloriesBurned?: number;
  logDate: string;
  notes?: string;
}

@Component({
  selector: 'app-workout-log',
  templateUrl: './workout-log.component.html',
  styleUrls: ['./workout-log.component.scss']
})
export class WorkoutLogComponent implements OnInit {

  workout = {
    activityType: '',
    durationMinutes: null as number | null,
    caloriesBurned: null as number | null,
    logDate: '',
    notes: ''
  };

  workouts: WorkoutLogResponse[] = [];

  isLoading = false;
  errorMessage: string | null = null;

  constructor(
    private workoutService: WorkoutService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadWorkouts();
  }

  loadWorkouts(): void {
    this.isLoading = true;
    this.workoutService.getMyLogs().subscribe({
      next: (data) => {
        this.workouts = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to load workouts', err);
        this.errorMessage = 'Could not load your workout logs';
        this.isLoading = false;
        this.snackBar.open('Failed to load workouts', 'Close', { duration: 4000 });
      }
    });
  }

  onSubmit(): void {
    if (!this.workout.activityType || this.workout.durationMinutes === null) {
      this.snackBar.open('Please fill required fields', 'Close', { duration: 3000 });
      return;
    }

    this.isLoading = true;

    const payload: WorkoutLogRequest = {
      activityType: this.workout.activityType,
      durationMinutes: this.workout.durationMinutes!, // safe because of check
      caloriesBurned: this.workout.caloriesBurned ?? undefined,
      logDate: this.workout.logDate || undefined,
      notes: this.workout.notes || undefined
    };

    this.workoutService.createLog(payload).subscribe({
      next: (response) => {
        this.snackBar.open('Workout logged successfully!', 'Close', { duration: 3000 });
        this.resetForm();
        this.loadWorkouts();
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to log workout', err);
        this.snackBar.open('Failed to log workout', 'Close', { duration: 4000 });
        this.isLoading = false;
      }
    });
  }

  resetForm(): void {
    this.workout = {
      activityType: '',
      durationMinutes: null,
      caloriesBurned: null,
      logDate: '',
      notes: ''
    };
  }

  formatDate(date: string): string {
    return new Date(date).toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    });
  }
}