import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
	standalone: false,
	selector: 'app-auth',
	templateUrl: './auth.component.html',
	styleUrls: ['./auth.component.css']
})
export class AuthComponent {
	username: string = '';
	password: string = '';

	constructor(private authService: AuthService, private router: Router) {}

	login() {
		this.authService.login(this.username, this.password).subscribe({
			next: (user) => {
				if (user) {
					// Redirect based on role
					if (user.role === 'ADMIN') {
						this.router.navigate(['/admin']);
					} else if (user.role === 'USER') {
						this.router.navigate(['/user']);
					}
				}
			},
			error: () => {
				alert('Invalid credentials');
			}
		});
	}
}
