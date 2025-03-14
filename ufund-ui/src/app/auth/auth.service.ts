import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
	providedIn: 'root'
})
export class AuthService {
	private apiUrl = 'http://localhost:8080/users/login';

	constructor(private http: HttpClient) {}

	login(username: string, password: string): Observable<any> {
		console.log("Attempting login with:", username, password);
		return this.http.post<any>(this.apiUrl, {username, password});
	}

	isLoggedIn(): boolean {
		return !!localStorage.getItem('user');
	}
}
