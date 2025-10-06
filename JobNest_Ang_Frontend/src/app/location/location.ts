import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-location',
  imports: [],
  templateUrl: './location.html',
  styleUrl: './location.css'
})
export class Location {

  routerService=inject(Router)

  goToHome(){
    this.routerService.navigate(['/home'])
  }

}
