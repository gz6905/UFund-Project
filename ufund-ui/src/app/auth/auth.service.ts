import { Injectable } from '@angular/core';

@Injectable({
	providedIn: 'root',
})
export class AuthService {
	private isAuthenticated = false;

	authenticate(username: string, password: string): boolean {
		if (username === 'admin' && password === 'password') {
			this.isAuthenticated = true;
			return true;
		}
		return false;
	}

	logout() {
		this.isAuthenticated = false;
	}

	isLoggedIn(): boolean {
		return this.isAuthenticated;
	}
}
