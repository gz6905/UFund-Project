import { Component, Input } from '@angular/core';
import { UserService } from '../user.service';
import { ActivatedRoute } from '@angular/router';
import { Need } from '../need';
import { User } from '../user';
import { NeedsService } from '../needs.service';
import { Location } from '@angular/common';

@Component({
	selector: 'app-basket',
	standalone: false,
	templateUrl: './basket.component.html',
	styleUrl: './basket.component.css'
})
export class BasketComponent {
	needs: Need[] = [];
    filteredNeeds: Need[] = [];
	@Input() user?: User;
	selectedQuantities: { [key: number]: number } = {};

	constructor(private needService: NeedsService, private userService: UserService, private route: ActivatedRoute, private location: Location) {}

	ngOnInit(): void {
		this.getNeeds();
		this.getUser();
    	this.filterNeeds("");
	}

	assignDefault() {
		this.filteredNeeds = Object.assign([], this.needs);
	}

	filterNeeds(value: string) {
		if (!value) {
			this.assignDefault();
		}
		this.needService.searchNeed(value).subscribe(list => this.filteredNeeds = list);
	}

	getUser() {
		const username = String(this.route.snapshot.paramMap.get('username'));
		this.userService.getUser(username).subscribe(user => this.user = user);
	}

	getNeeds() {
		this.needService.getNeeds().subscribe(needs => this.needs = needs);
	}

  	addToBasket(name: string, id: number, quantity: number) {
    	const selectedNeed = this.needs.find(n => n.id === id);
  
		if (!selectedNeed) {
		console.error('Need not found');
		return;
		}
	
		if (quantity <= 0 || quantity > selectedNeed.quantity) {
		console.error(`Invalid quantity. Please select a quantity between 1 and ${selectedNeed.quantity}`);
		return;
		}
	
		const username = this.user?.username;
		if (!username) {
		console.error('User is not logged in');
		return;
		}
	
		console.log('Selected quantity:', quantity);  // error checking
		this.userService.addToBasket(username, id, quantity).subscribe(
		(response) => {
			console.log('Item added to basket:', response);
			selectedNeed.quantity -= quantity;
			this.getUser();
			this.getNeeds();
		},
		(error) => {
			console.error('Error adding item to basket:', error);
		});
	}

	removeFromBasket(id: number) {
		this.userService.removeFromBasket(String(this.user?.username), id).subscribe(need => {this.user?.basket.splice(this.user?.basket.indexOf(need), 1);
			const removedNeed = this.needs.find(n => n.id === id);
			if (removedNeed) {
				removedNeed.quantity += 1;
			}
			this.getNeeds();
		});
	}

	checkoutBasket() {
		if (!this.user || this.user.basket.length === 0) return;
		this.userService.checkoutBasket(this.user.username).subscribe(() => {
			this.user!.basket = [];
			this.getNeeds();
		});
	}

	logout() {
		this.location.back();
	}
}
