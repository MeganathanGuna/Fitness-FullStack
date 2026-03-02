import { Component, OnInit } from '@angular/core';
import { UserService } from '../../services/user.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {

  profile: any = null;
  updateData: any = {}; // will be populated from profile

  isLoading = false;

  constructor(private userService: UserService, private snackBar: MatSnackBar) {}

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.isLoading = true;
    this.userService.getProfile().subscribe({
      next: (data) => {
        this.profile = data;
        // Pre-fill form with current values
        this.updateData = {
          age: data.age,
          gender: data.gender,
          heightCm: data.heightCm,
          weightKg: data.weightKg,
          fitnessGoal: data.fitnessGoal,
          preferences: data.preferences
        };
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Profile load failed:', err);
        this.snackBar.open('Failed to load profile', 'Close', { duration: 4000 });
        this.isLoading = false;
      }
    });
  }

  updateProfile() {
    if (!this.updateData.age || !this.updateData.heightCm || !this.updateData.weightKg || !this.updateData.fitnessGoal) {
      this.snackBar.open('Please fill required fields', 'Close', { duration: 3000 });
      return;
    }

    this.isLoading = true;
    this.userService.updateProfile(this.updateData).subscribe({
      next: (updated) => {
        this.profile = updated; // refresh display
        this.snackBar.open('Profile updated successfully!', 'OK', { duration: 4000 });
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Update failed:', err);
        this.snackBar.open('Failed to update profile', 'Close', { duration: 4000 });
        this.isLoading = false;
      }
    });
  }
}