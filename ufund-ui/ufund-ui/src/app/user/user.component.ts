import { Component } from '@angular/core';
import { AuthService } from '../services/auth.service';

@Component({
    standalone: false,
	selector: 'app-user',
	templateUrl: './user.component.html',
	styleUrls: ['./user.component.css']
})
export class UserComponent {
	constructor(private authService: AuthService) {}

	logout() {
		this.authService.logout();
	}
}
