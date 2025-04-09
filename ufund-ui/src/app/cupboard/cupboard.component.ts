import { Component } from '@angular/core';
import { Need } from '../need';
import { NeedsService } from '../needs.service';
import { NgFor } from '@angular/common';
import { Location } from '@angular/common';
import { BundlesService } from '../bundles.service';
import { Router } from '@angular/router';
import { Bundle } from '../bundle';

@Component({
  selector: 'app-cupboard',
  standalone: false,
  templateUrl: './cupboard.component.html',
  styleUrl: './cupboard.component.css'
})
export class CupboardComponent {
  needs: Need[] = [];
  bundles: Bundle[] = [];

  constructor(private needService: NeedsService, private location: Location, private bundleService: BundlesService, private router: Router){}

  ngOnInit(): void{
    this.getNeeds();
    this.getBundles();
  }

  getNeeds(){
    this.needService.getNeeds().subscribe(needs => this.needs = needs);
  }

  getBundles(){
    this.bundleService.getBundles().subscribe(bundles => {
      for(let i = 0; i < bundles.length; i++){
        this.bundleService.findTotal(bundles[i]);
      }
      this.bundles = bundles});
  }

  add(name: string, cost: number, quantity: number, type: string){
    name = name.trim();
    type = type.trim();
    this.needService.addNeed({name, cost, quantity, type} as Need).subscribe(need => {this.needs.push(need)});
  }

  delete(need: Need) {
    this.needService.deleteNeed(need.id).subscribe(() => {
      this.needs = this.needs.filter(n => n !== need);
    });
  }
  
  update(name: string, cost: number, quantity: number, type: string, id: number){
    this.needService.updateNeed({name, cost, quantity, type, id} as Need).subscribe();
  }

  logout(){
    this.router.navigate([""]);
  }

  editBundle(bundle: Bundle){
    if(this.bundles.includes(bundle)){
      this.router.navigate([`bundle/${bundle.name}`]);
    }
  }

  createBundle(name: string){
    for(let i = 0; i < this.bundles.length; i++){
      if(this.bundles[i].name === name){
        console.log("Already exists");
        alert("Bundle already exists");
        return;
      }
    }
    this.bundleService.createBundle(name).subscribe(bundle => {this.bundles.push(bundle); this.editBundle(bundle)});
  }

  deleteBundle(bundle: Bundle){
    this.bundleService.deleteBundle(bundle.name).subscribe(() => {
      this.bundles = this.bundles.filter(n => n !== bundle);
    });
  }
}