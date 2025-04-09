import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { UserService } from '../user.service';

@Component({
	standalone: false,
	selector: 'app-login',
	templateUrl: './login.component.html',
	styleUrls: ['./login.component.css']
})
export class LoginComponent {
	username: string = '';
	password: string = '';

	constructor(private authService: AuthService, private userService: UserService, private router: Router) {}

	login(signingUp: boolean) {
		if (signingUp) {
			this.userService.getUser(this.username).subscribe({
				next: () => {
					alert('Username already exists.');
				},
				error: () => {
					this.userService.createUser(this.username, this.password, 'USER').subscribe({
						next: () => {
							alert('Account created! You can now log in.');
							this.username = '';
							this.password = '';
						},
						error: () => {
							alert('Error creating user.');
						}
					});
				}
			});
		} else {
			// Login logic
			this.authService.login(this.username, this.password).subscribe({
				next: (user) => {
					console.log('Login successful', user);
					if (user) {
						this.userService.getBasketTotal(user.username).subscribe();
						if (user.role === 'ADMIN') {
							this.router.navigate(['/admin']);
						} else if (user.role === 'USER') {
							this.router.navigate([`/user/${user.username}`]);
						}
					}
				},
				error: () => {
					alert('Invalid credentials');
				}
			});
		}
	}	
}
