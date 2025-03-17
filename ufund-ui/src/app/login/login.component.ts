import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

@Component({
	standalone: false,
	selector: 'app-login',
	templateUrl: './login.component.html',
	styleUrls: ['./login.component.css']
})
export class LoginComponent {
	username: string = '';
	password: string = '';

	constructor(private authService: AuthService, private router: Router) {}

  login() {
    this.authService.login(this.username, this.password).subscribe({
      next: (user) => {
        console.log('Login successful', user);
        if (user) {
          if (user.role === 'ADMIN') {
            this.router.navigate(['/admin']);
          } else if (user.role === 'USER') {
            this.router.navigate([`/user/${user.username}`]);
          }
        }
      },
      error: (err) => {
        console.log('Error: ', err);
        alert('Invalid credentials');
      }
    });
  }
  
}
