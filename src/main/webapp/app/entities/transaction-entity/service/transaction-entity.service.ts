import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ITransactionEntity, NewTransactionEntity } from '../transaction-entity.model';

export type PartialUpdateTransactionEntity = Partial<ITransactionEntity> & Pick<ITransactionEntity, 'id'>;

type RestOf<T extends ITransactionEntity | NewTransactionEntity> = Omit<T, 'date'> & {
  date?: string | null;
};

export type RestTransactionEntity = RestOf<ITransactionEntity>;

export type NewRestTransactionEntity = RestOf<NewTransactionEntity>;

export type PartialUpdateRestTransactionEntity = RestOf<PartialUpdateTransactionEntity>;

export type EntityResponseType = HttpResponse<ITransactionEntity>;
export type EntityArrayResponseType = HttpResponse<ITransactionEntity[]>;

@Injectable({ providedIn: 'root' })
export class TransactionEntityService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/transaction-entities');

  create(transactionEntity: NewTransactionEntity): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionEntity);
    return this.http
      .post<RestTransactionEntity>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(transactionEntity: ITransactionEntity): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionEntity);
    return this.http
      .put<RestTransactionEntity>(`${this.resourceUrl}/${this.getTransactionEntityIdentifier(transactionEntity)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(transactionEntity: PartialUpdateTransactionEntity): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionEntity);
    return this.http
      .patch<RestTransactionEntity>(`${this.resourceUrl}/${this.getTransactionEntityIdentifier(transactionEntity)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTransactionEntity>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTransactionEntity[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getTransactionEntityIdentifier(transactionEntity: Pick<ITransactionEntity, 'id'>): number {
    return transactionEntity.id;
  }

  compareTransactionEntity(o1: Pick<ITransactionEntity, 'id'> | null, o2: Pick<ITransactionEntity, 'id'> | null): boolean {
    return o1 && o2 ? this.getTransactionEntityIdentifier(o1) === this.getTransactionEntityIdentifier(o2) : o1 === o2;
  }

  addTransactionEntityToCollectionIfMissing<Type extends Pick<ITransactionEntity, 'id'>>(
    transactionEntityCollection: Type[],
    ...transactionEntitiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const transactionEntities: Type[] = transactionEntitiesToCheck.filter(isPresent);
    if (transactionEntities.length > 0) {
      const transactionEntityCollectionIdentifiers = transactionEntityCollection.map(transactionEntityItem =>
        this.getTransactionEntityIdentifier(transactionEntityItem),
      );
      const transactionEntitiesToAdd = transactionEntities.filter(transactionEntityItem => {
        const transactionEntityIdentifier = this.getTransactionEntityIdentifier(transactionEntityItem);
        if (transactionEntityCollectionIdentifiers.includes(transactionEntityIdentifier)) {
          return false;
        }
        transactionEntityCollectionIdentifiers.push(transactionEntityIdentifier);
        return true;
      });
      return [...transactionEntitiesToAdd, ...transactionEntityCollection];
    }
    return transactionEntityCollection;
  }

  protected convertDateFromClient<T extends ITransactionEntity | NewTransactionEntity | PartialUpdateTransactionEntity>(
    transactionEntity: T,
  ): RestOf<T> {
    return {
      ...transactionEntity,
      date: transactionEntity.date?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restTransactionEntity: RestTransactionEntity): ITransactionEntity {
    return {
      ...restTransactionEntity,
      date: restTransactionEntity.date ? dayjs(restTransactionEntity.date) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTransactionEntity>): HttpResponse<ITransactionEntity> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTransactionEntity[]>): HttpResponse<ITransactionEntity[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
