import { Component, Input } from '@angular/core';
import { Need } from '../need';
import { Bundle } from '../bundle';
import { NeedsService } from '../needs.service';
import { BundlesService } from '../bundles.service';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  selector: 'app-bundles',
  standalone: false,
  templateUrl: './bundles.component.html',
  styleUrl: './bundles.component.css'
})
export class BundlesComponent {
  needs: Need[] = []
  @Input() bundle?: Bundle

  constructor(private needsService: NeedsService, private bundleService: BundlesService, private route: ActivatedRoute, private location: Location){}

  ngOnInit(): void{
    this.getBundle();
    this.getNeeds();
  }

  getBundle(){
    const name = this.route.snapshot.paramMap.get('name')
    this.bundleService.getBundle(String(name)).subscribe(bundle => {this.bundle = bundle, this.bundle.cost = this.bundleService.findTotal(bundle)})
  }

  getNeeds(){
    this.needsService.getNeeds().subscribe(needs => this.needs = needs)
  }

  addNeed(need: Need, quantity: number){
    console.log(String(this.bundle?.name));
    this.bundleService.addNeed(String(this.bundle?.name), need, quantity).subscribe(need => {
      for(let i = 0; i < Number(this.bundle?.needs.length); i++){
        if(this.bundle?.needs[i].name === need.name && quantity > 0){
          this.bundle.needs[i] = need;
          this.bundleService.findTotal(this.bundle as Bundle)
          return;
        }
      }
      this.bundle?.needs.push(need);
      this.bundleService.findTotal(this.bundle as Bundle)
    });
  }

  removeNeed(need: Need) {
    // Ensure bundle exists before proceeding
    if (!this.bundle) return;

    const index: number = this.bundle.needs.indexOf(need);
    if (index === -1) return;

    this.bundleService.removeNeed(String(this.bundle.name), need)
      .subscribe(() => {
        this.bundle!.needs.splice(index, 1);
        // Update the total cost after removal
        this.bundle!.cost = this.bundleService.findTotal(this.bundle!);
      });
  }

  logout(){
    this.location.back();
  }
}
