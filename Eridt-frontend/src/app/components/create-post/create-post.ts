import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { PostService } from '../../services/post';
import { Suberidt } from '../../services/suberidt';

@Component({
  selector: 'app-create-post',
  imports: [FormsModule, RouterLink],
  templateUrl: './create-post.html',
  styleUrl: './create-post.css',
})
export class CreatePost implements OnInit {
  postData = {title: '' , content: ''};
  suberidtId: number | null = null;
  isLoading = false;
  communityName= ''
  errorMessage = ''

  constructor(
    private postService: PostService,
    private suberidtService: Suberidt,
    private route: ActivatedRoute,
    private router: Router) {}

  ngOnInit() {
    const idParam = this.route.snapshot.paramMap.get('id');

    if (idParam) {
      this.suberidtId = +idParam;

      this.suberidtService.getAllSuberidts().subscribe({
        next: (data) => {
          const current = data.find((c) => c.id == this.suberidtId);
          if (current) this.communityName = current.name;
        },
        error: (err) => console.error('Failed to fetch communities', err),
      });
    }
  }

  onSubmit() {
    if (!this.suberidtId) { return; }
    this.isLoading = true;
    this.errorMessage = '';

    this.postService.createPost(this.suberidtId, this.postData).subscribe({
      next: () => {
        this.router.navigate([`/e/${this.suberidtId}`]);
      },
      error: (e) => {
        console.error('Failed to create post ', e);
        this.errorMessage = e;
        this.isLoading = false;
      }
    })
  }
}
