import { Component } from '@angular/core';
import { Need } from '../need';
import { NeedsService } from '../needs.service';
import { NgFor } from '@angular/common';
import { Location } from '@angular/common';

@Component({
  selector: 'app-cupboard',
  standalone: false,
  templateUrl: './cupboard.component.html',
  styleUrl: './cupboard.component.css'
})
export class CupboardComponent {
  needs: Need[] = [];

  constructor(private needService: NeedsService, private location: Location){}

  ngOnInit(): void{
    this.getNeeds();
  }

  getNeeds(){
    this.needService.getNeeds().subscribe(needs => this.needs = needs);
  }

  add(name: string, cost: number, quantity: number, type: string){
    name = name.trim();
    type = type.trim();
    this.needService.addNeed({name, cost, quantity, type} as Need).subscribe(need => {this.needs.push(need)});
  }

  delete(need: Need){
    this.needs.filter(n => n !== need);
    this.needService.deleteNeed(need.id).subscribe(need => this.needs.splice(this.needs.indexOf(need), 1));
  }

  update(name: string, cost: number, quantity: number, type: string, id: number){
    this.needService.updateNeed({name, cost, quantity, type, id} as Need).subscribe();
  }

  logout(){
    this.location.back();
  }
}