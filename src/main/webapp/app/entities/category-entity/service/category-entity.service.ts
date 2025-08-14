import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICategoryEntity, NewCategoryEntity } from '../category-entity.model';

export type PartialUpdateCategoryEntity = Partial<ICategoryEntity> & Pick<ICategoryEntity, 'id'>;

export type EntityResponseType = HttpResponse<ICategoryEntity>;
export type EntityArrayResponseType = HttpResponse<ICategoryEntity[]>;

@Injectable({ providedIn: 'root' })
export class CategoryEntityService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/category-entities');

  create(categoryEntity: NewCategoryEntity): Observable<EntityResponseType> {
    return this.http.post<ICategoryEntity>(this.resourceUrl, categoryEntity, { observe: 'response' });
  }

  update(categoryEntity: ICategoryEntity): Observable<EntityResponseType> {
    return this.http.put<ICategoryEntity>(`${this.resourceUrl}/${this.getCategoryEntityIdentifier(categoryEntity)}`, categoryEntity, {
      observe: 'response',
    });
  }

  partialUpdate(categoryEntity: PartialUpdateCategoryEntity): Observable<EntityResponseType> {
    return this.http.patch<ICategoryEntity>(`${this.resourceUrl}/${this.getCategoryEntityIdentifier(categoryEntity)}`, categoryEntity, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<ICategoryEntity>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<ICategoryEntity[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCategoryEntityIdentifier(categoryEntity: Pick<ICategoryEntity, 'id'>): number {
    return categoryEntity.id;
  }

  compareCategoryEntity(o1: Pick<ICategoryEntity, 'id'> | null, o2: Pick<ICategoryEntity, 'id'> | null): boolean {
    return o1 && o2 ? this.getCategoryEntityIdentifier(o1) === this.getCategoryEntityIdentifier(o2) : o1 === o2;
  }

  addCategoryEntityToCollectionIfMissing<Type extends Pick<ICategoryEntity, 'id'>>(
    categoryEntityCollection: Type[],
    ...categoryEntitiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const categoryEntities: Type[] = categoryEntitiesToCheck.filter(isPresent);
    if (categoryEntities.length > 0) {
      const categoryEntityCollectionIdentifiers = categoryEntityCollection.map(categoryEntityItem =>
        this.getCategoryEntityIdentifier(categoryEntityItem),
      );
      const categoryEntitiesToAdd = categoryEntities.filter(categoryEntityItem => {
        const categoryEntityIdentifier = this.getCategoryEntityIdentifier(categoryEntityItem);
        if (categoryEntityCollectionIdentifiers.includes(categoryEntityIdentifier)) {
          return false;
        }
        categoryEntityCollectionIdentifiers.push(categoryEntityIdentifier);
        return true;
      });
      return [...categoryEntitiesToAdd, ...categoryEntityCollection];
    }
    return categoryEntityCollection;
  }
}
