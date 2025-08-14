import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IAccountEntity, NewAccountEntity } from '../account-entity.model';

export type PartialUpdateAccountEntity = Partial<IAccountEntity> & Pick<IAccountEntity, 'id'>;

export type EntityResponseType = HttpResponse<IAccountEntity>;
export type EntityArrayResponseType = HttpResponse<IAccountEntity[]>;

@Injectable({ providedIn: 'root' })
export class AccountEntityService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/account-entities');

  create(accountEntity: NewAccountEntity): Observable<EntityResponseType> {
    return this.http.post<IAccountEntity>(this.resourceUrl, accountEntity, { observe: 'response' });
  }

  update(accountEntity: IAccountEntity): Observable<EntityResponseType> {
    return this.http.put<IAccountEntity>(`${this.resourceUrl}/${this.getAccountEntityIdentifier(accountEntity)}`, accountEntity, {
      observe: 'response',
    });
  }

  partialUpdate(accountEntity: PartialUpdateAccountEntity): Observable<EntityResponseType> {
    return this.http.patch<IAccountEntity>(`${this.resourceUrl}/${this.getAccountEntityIdentifier(accountEntity)}`, accountEntity, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IAccountEntity>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IAccountEntity[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getAccountEntityIdentifier(accountEntity: Pick<IAccountEntity, 'id'>): number {
    return accountEntity.id;
  }

  compareAccountEntity(o1: Pick<IAccountEntity, 'id'> | null, o2: Pick<IAccountEntity, 'id'> | null): boolean {
    return o1 && o2 ? this.getAccountEntityIdentifier(o1) === this.getAccountEntityIdentifier(o2) : o1 === o2;
  }

  addAccountEntityToCollectionIfMissing<Type extends Pick<IAccountEntity, 'id'>>(
    accountEntityCollection: Type[],
    ...accountEntitiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const accountEntities: Type[] = accountEntitiesToCheck.filter(isPresent);
    if (accountEntities.length > 0) {
      const accountEntityCollectionIdentifiers = accountEntityCollection.map(accountEntityItem =>
        this.getAccountEntityIdentifier(accountEntityItem),
      );
      const accountEntitiesToAdd = accountEntities.filter(accountEntityItem => {
        const accountEntityIdentifier = this.getAccountEntityIdentifier(accountEntityItem);
        if (accountEntityCollectionIdentifiers.includes(accountEntityIdentifier)) {
          return false;
        }
        accountEntityCollectionIdentifiers.push(accountEntityIdentifier);
        return true;
      });
      return [...accountEntitiesToAdd, ...accountEntityCollection];
    }
    return accountEntityCollection;
  }
}
