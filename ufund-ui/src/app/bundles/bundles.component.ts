import { Component, Input } from '@angular/core';
import { Need } from '../need';
import { Bundle } from '../bundle';
import { NeedsService } from '../needs.service';
import { BundlesService } from '../bundles.service';
import { ActivatedRoute } from '@angular/router';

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
    this.getNeeds;
  }

  getBundle(){
    const name = this.route.snapshot.paramMap.get('name')
    this.bundleService.getBundle('name').subscribe(bundle => this.bundle = bundle)
  }

  getNeeds(){
    this.needsService.getNeeds().subscribe(needs => this.needs = needs)
  }

  addNeed(need: Need){
    this.bundleService.addNeed(String(this.bundle?.name), need).subscribe()
  }

  removeNeed(need: Need){
    this.bundleService.removeNeed(String(this.bundle?.name), need).subscribe()
  }
}
