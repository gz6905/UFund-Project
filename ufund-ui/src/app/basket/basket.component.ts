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
	@Input() user?: User;
	selectedQuantities: { [key: number]: number } = {}; // Store user input

	constructor(private needService: NeedsService, private userService: UserService, private route: ActivatedRoute, private location: Location) {}

	ngOnInit(): void {
		this.getNeeds();
		this.getUser();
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
  
    // Validate that quantity is correctly passed
    if (!selectedNeed) {
      console.error('Need not found');
      return;
    }
  
    // Check that the input quantity is valid
    if (quantity <= 0 || quantity > selectedNeed.quantity) {
      console.error('Invalid quantity. Please select a quantity between 1 and ' + selectedNeed.quantity);
      return;
    }
  
    const username = this.user?.username;
    if (!username) {
      console.error('User is not logged in');
      return;
    }
  
    // Log the quantity to check if it's correct
    console.log('Selected quantity:', quantity);
  
    // Proceed with adding to the basket
    this.userService.addToBasket(username, id, quantity).subscribe(
      (response) => {
        console.log('Item added to basket:', response);
        // Handle response (e.g., update UI, notify user)
      },
      (error) => {
        console.error('Error adding item to basket:', error);
        // Handle error (e.g., show error message to user)
      }
    );
  }
  
  
  
  removeFromBasket(id: number) {
    const username = this.user?.username;
    if (!username) {
      console.error('User is not logged in');
      return;
    }
  
    this.userService.removeFromBasket(username, id).subscribe(() => {
      const index = this.user?.basket.findIndex(n => n.id === id);
      if (index !== undefined && index !== -1) {
        this.user?.basket.splice(index, 1); // Update basket UI directly
      }
    });
  }
  

	checkoutBasket() {
		if (!this.user || !this.user.basket.length) return; // Don't allow empty checkout

		// Remove all items from cupboard (set quantities to 0)
		this.user.basket.forEach(need => {
			const cupboardNeed = this.needs.find(n => n.id === need.id);
			if (cupboardNeed) cupboardNeed.quantity = 0; // Reflect change in UI
		});

		this.userService.checkoutBasket(String(this.user?.username)).subscribe(() => {
			this.user!.basket = []; // Clear basket in UI
		});
	}

	logout() {
		this.location.back();
	}
}
