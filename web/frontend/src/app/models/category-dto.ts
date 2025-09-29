import {SubCategoryDto} from "./subcategory-dto";

export interface CategoryDto {
  categoryId: number,
  categoryName: string,
  subcategories: SubCategoryDto[],
  isActive?: boolean
}
