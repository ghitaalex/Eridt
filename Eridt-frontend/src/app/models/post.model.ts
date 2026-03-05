export interface Post {
  id: number;
  title: string;
  content: string;
  authorName: string;
  authorId: number;
  imageUrl?: string;
  suberidtName: string;
  suberidtId: number;
  createdAt: string;
  goodCounter: number;
  badCounter: number;
  whatCounter: number;
}
