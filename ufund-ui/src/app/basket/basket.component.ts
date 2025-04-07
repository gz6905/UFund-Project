import { Component, Input } from '@angular/core';
import { UserService } from '../user.service';
import { ActivatedRoute } from '@angular/router';
import { Need } from '../need';
import { User } from '../user';
import { NeedsService } from '../needs.service';
import { Location } from '@angular/common';
import { interval, Subscription } from 'rxjs';
import { ChangeDetectorRef } from '@angular/core';  // Import this at the top


@Component({
	selector: 'app-basket',
	standalone: false,
	templateUrl: './basket.component.html',
	styleUrl: './basket.component.css'
})
export class BasketComponent {
    intervalSubscription: Subscription = new Subscription;
	needs: Need[] = [];
    filteredNeeds: Need[] = [];
	@Input() user?: User;
	selectedQuantities: { [key: number]: number } = {};
    private cdRef: ChangeDetectorRef | undefined;

	constructor(private needService: NeedsService, private userService: UserService, private route: ActivatedRoute, private location: Location) {}
	ngOnInit(): void {
		this.getNeeds();
		this.getUser();
    	this.filterNeeds("");
        //this.intervalSubscription = interval(1000).subscribe(() => {
        //    this.getNeeds();
        //});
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
        // If (in basket) {
        //  updateBasketQuantity
        //}
        // NOTE - A NEW LIST SHOULD WORK TO UPDATE ANGULAR 
        // - (cuz issue with remove from basket and new/old list)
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
        //if (this.user?.basket.filter(n => n.id === id).length != 0) {
        //    var t = this.user?.basket.filter(n => n.id === id);
        //    if (t != undefined) {
        //        var g = t[0];
        //        g.quantity += quantity;
        //    }
        //} else {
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
    //}
	}

    trackByFn(index: number, item: any): any {
        return item.id; // Use a unique identifier like 'id'
    }

	removeFromBasket(need: Need) {

        /// NOW THERE IS AN ISSUE WITH MULTIPLE OF THE SAME ITEM
		this.userService.removeFromBasket(String(this.user?.username), need.id).subscribe(() => {
            this.user!.basket = this.user!.basket.filter(n => n.id !== need.id && need.quantity !== need.quantity);
            const removedNeed = this.needs.find(n => n.id === need.id && n.quantity === need.quantity);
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
