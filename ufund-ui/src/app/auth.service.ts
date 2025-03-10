import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Injectable({
	providedIn: 'root'
})
export class AuthService {
	constructor(private http: HttpClient, private router: Router) {}

	login(username: string, password: string) {
		this.http.post<any>('http://localhost:8080/users/login', { username, password }).subscribe(user => {
			localStorage.setItem('role', user.role);
			localStorage.setItem('username', user.username);
			if (user.role === 'ADMIN') {
				this.router.navigate(['/admin']);
			} else {
				this.router.navigate(['/user']);
			}
		}, error => {
			alert('Login failed');
		});
	}

	logout() {
		localStorage.removeItem('role');
		localStorage.removeItem('username');
		this.router.navigate(['/login']);
	}

	getRole(): string | null {
		return localStorage.getItem('role');
	}

	isAdmin(): boolean {
		return this.getRole() === 'ADMIN';
	}

	isUser(): boolean {
		return this.getRole() === 'USER';
	}

	isLoggedIn(): boolean {
		return this.getRole() !== null;
	}
}
