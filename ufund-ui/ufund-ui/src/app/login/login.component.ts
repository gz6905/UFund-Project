import { Component } from '@angular/core';
import { AuthService } from '../services/auth.service';

@Component({
    standalone: false,
	selector: 'app-login',
	templateUrl: './login.component.html',
	styleUrls: ['./login.component.css']
})
export class LoginComponent {
	username = '';
	password = '';

	constructor(private authService: AuthService) {}

	login() {
		this.authService.login(this.username, this.password);
	}
}
