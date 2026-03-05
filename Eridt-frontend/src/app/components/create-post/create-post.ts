import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PostService } from '../../services/post';
import { Suberidt } from '../../services/suberidt';

@Component({
  selector: 'app-create-post',
  imports: [FormsModule],
  templateUrl: './create-post.html',
  styleUrl: './create-post.css',
})
export class CreatePost implements OnInit {
  postData: { title: string; content: string; imageUrl?: string } = { title: '', content: '' };
  suberidtId: number | null = null;
  isLoading = false;
  communityName = '';
  errorMessage = '';

  selectedFile: File | null = null;
  isUploadingImage: boolean = false;

  imagePreview: string | ArrayBuffer | null = null;

  constructor(
    private postService: PostService,
    private suberidtService: Suberidt,
    private route: ActivatedRoute,
    private router: Router,
  ) {}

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

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;

      const reader = new FileReader();
      reader.onload = () => {
        this.imagePreview = reader.result;
      };
      reader.readAsDataURL(file);
    }
  }

  removeImage() {
    this.selectedFile = null;
    this.imagePreview = null;
  }

  onSubmit() {
    if (!this.postData.title.trim() || !this.postData.content.trim() || this.suberidtId === null) {
      this.errorMessage = 'Title and Content are required.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    if (this.selectedFile) {
      this.isUploadingImage = true;
      this.postService.uploadMedia(this.selectedFile).subscribe({
        next: (imageUrl) => {
          this.postData.imageUrl = imageUrl;
          this.submitFinalPost(this.postData);
        },
        error: (err) => {
          console.error('Image upload failed', err);
          this.isLoading = false;
          this.isUploadingImage = false;
          this.errorMessage = 'Failed to upload image. Please try again.';
        },
      });
    } else {
      this.submitFinalPost(this.postData);
    }
  }

  private submitFinalPost(postData: any) {
    this.postService.createPost(this.suberidtId!, postData).subscribe({
      next: () => this.router.navigate(['/e', this.suberidtId]),
      error: (err) => {
        console.error('Post creation failed', err);
        this.isLoading = false;
        this.isUploadingImage = false;
        this.errorMessage = 'Failed to create post. Please try again.';
      },
    });
  }
}
