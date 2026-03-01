import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Suberidt } from '../../services/suberidt';

@Component({
  selector: 'app-community',
  imports: [RouterLink],
  templateUrl: './community.html',
  styleUrl: './community.css',
})
export class Community implements OnInit {
  communityId: number | null = null;
  communityName= '';
  constructor(private route : ActivatedRoute,
              private suberidtService : Suberidt) { }

  ngOnInit() {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) this.communityId = +idParam;

    this.suberidtService.getAllSuberidts().subscribe({
      next: (data) => {
        if (data.length === 0) return;

        const current = data.find((c) => c.id == this.communityId);
        if (current) this.communityName = current.name;

        if (current) {
          this.communityName = current.name;
        } else {
          console.error('Could not find a community with ID:', this.communityId);
        }
      },
      error: (err) => console.error('Failed to fetch communities', err),
    });
  }
}
