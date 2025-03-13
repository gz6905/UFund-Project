import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
	providedIn: 'root'
})
export class AuthService {
	private apiUrl = 'http://localhost:8080/users/login'; // Replace with actual backend URL

	constructor(private http: HttpClient) {}

	login(username: string, password: string): Observable<any> {
		const loginPayload = { username, password };
		return this.http.post<any>(this.apiUrl, loginPayload);
	}

	logout() {
		// You can implement logout logic here if needed
	}

	isLoggedIn(): boolean {
		return !!localStorage.getItem('user');
	}
}
