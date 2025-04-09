import { Component, Input } from '@angular/core';
import { UserService } from '../user.service';
import { ActivatedRoute, Router } from '@angular/router';
import { Need } from '../need';
import { User } from '../user';
import { NeedsService } from '../needs.service';
import { Location } from '@angular/common';
import { Bundle } from '../bundle';
import { BundlesService } from '../bundles.service';
import { ChangeDetectorRef } from '@angular/core';

@Component({
	selector: 'app-basket',
	standalone: false,
	templateUrl: './basket.component.html',
	styleUrl: './basket.component.css'
})
export class BasketComponent {
	needs: Need[] = [];
	bundles: Bundle[] = [];
    filteredNeeds: Need[] = [];
	@Input() user?: User;
	selectedQuantities: { [key: number]: number } = {};
	totalCost: number = 0;

	constructor(private needService: NeedsService, private bundleService: BundlesService, private userService: UserService, 
		private route: ActivatedRoute, private location: Location, private router: Router, private cdr: ChangeDetectorRef) {}

	ngOnInit(): void {
		this.getUser();
		this.getNeeds();
    	this.filterNeeds("");
		this.getBundles();

	}

	getBundles(){
		this.bundleService.getBundles().subscribe(bundles => {
			for(let i = 0; i < bundles.length; i++){
			  this.bundleService.findTotal(bundles[i]);
			}
			this.bundles = bundles});
	}

	addBundle(bundle: Bundle){
		const bundleNeeds: Need[] = bundle.needs;
		for(let i = 0; i < bundleNeeds.length; i++){
			var need: Need = bundleNeeds[i];
			this.addToBasket(String(this.user?.username), need.id, need.quantity)
		}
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
		this.userService.getUser(username).subscribe(user => {
			this.user = user
			this.getBasketTotal();
		});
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
			const updatedNeed = { ...selectedNeed, quantity: selectedNeed.quantity - quantity };
			selectedNeed.quantity -= quantity;
			this.filteredNeeds = this.filteredNeeds.map(need =>
				need.id === id ? updatedNeed : need
			);
			this.getUser();
			this.getNeeds();
			this.getBasketTotal();
		},
		(error) => {
			console.error('Error adding item to basket:', error);
		});
	}

    trackByFn(index: number, item: any): any {
        return item.id;
    }

	removeFromBasket(need: Need) {
        this.userService.removeFromBasket(String(this.user?.username), need.id).subscribe(
            (response) => {
                this.getUser();
                const removedNeed = this.filteredNeeds.find(n => n.id === need.id);
                if (removedNeed) {
                    removedNeed.quantity += need.quantity;
                }
				this.getBasketTotal();
            },
            (error) => {
                console.error('Error removing item from basket:', error);
            }
        );
	}

	checkoutBasket() {
		if (!this.user || this.user.basket.length === 0) return;
		
        this.userService.checkoutBasket(this.user.username).subscribe((response) => {
                this.user!.basket = [];
                this.getUser();
			    this.getNeeds();
				this.totalCost = 0;
		});
	}

	getBasketTotal() {
		if (this.user?.username) {
			this.userService.getBasketTotal(this.user.username).subscribe(
				(response) => {
					this.totalCost = response;
				},
				(error) => {
					console.error('Error fetching basket total:', error);
				}
			);
		}
	}

	logout() {
		this.router.navigate([""]);
	}

	getBasketTotal() {
		if (this.user?.username) {
			this.userService.getBasketTotal(this.user.username).subscribe(
				(response) => {
					this.totalCost = response;
				},
				(error) => {
					console.error('Error fetching basket total:', error);
				}
			);
		}
	}
}
