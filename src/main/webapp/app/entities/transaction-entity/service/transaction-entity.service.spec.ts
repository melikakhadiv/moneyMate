import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ITransactionEntity } from '../transaction-entity.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../transaction-entity.test-samples';

import { RestTransactionEntity, TransactionEntityService } from './transaction-entity.service';

const requireRestSample: RestTransactionEntity = {
  ...sampleWithRequiredData,
  date: sampleWithRequiredData.date?.toJSON(),
};

describe('TransactionEntity Service', () => {
  let service: TransactionEntityService;
  let httpMock: HttpTestingController;
  let expectedResult: ITransactionEntity | ITransactionEntity[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TransactionEntityService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a TransactionEntity', () => {
      const transactionEntity = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(transactionEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TransactionEntity', () => {
      const transactionEntity = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(transactionEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TransactionEntity', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TransactionEntity', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TransactionEntity', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addTransactionEntityToCollectionIfMissing', () => {
      it('should add a TransactionEntity to an empty array', () => {
        const transactionEntity: ITransactionEntity = sampleWithRequiredData;
        expectedResult = service.addTransactionEntityToCollectionIfMissing([], transactionEntity);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(transactionEntity);
      });

      it('should not add a TransactionEntity to an array that contains it', () => {
        const transactionEntity: ITransactionEntity = sampleWithRequiredData;
        const transactionEntityCollection: ITransactionEntity[] = [
          {
            ...transactionEntity,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTransactionEntityToCollectionIfMissing(transactionEntityCollection, transactionEntity);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TransactionEntity to an array that doesn't contain it", () => {
        const transactionEntity: ITransactionEntity = sampleWithRequiredData;
        const transactionEntityCollection: ITransactionEntity[] = [sampleWithPartialData];
        expectedResult = service.addTransactionEntityToCollectionIfMissing(transactionEntityCollection, transactionEntity);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(transactionEntity);
      });

      it('should add only unique TransactionEntity to an array', () => {
        const transactionEntityArray: ITransactionEntity[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const transactionEntityCollection: ITransactionEntity[] = [sampleWithRequiredData];
        expectedResult = service.addTransactionEntityToCollectionIfMissing(transactionEntityCollection, ...transactionEntityArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const transactionEntity: ITransactionEntity = sampleWithRequiredData;
        const transactionEntity2: ITransactionEntity = sampleWithPartialData;
        expectedResult = service.addTransactionEntityToCollectionIfMissing([], transactionEntity, transactionEntity2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(transactionEntity);
        expect(expectedResult).toContain(transactionEntity2);
      });

      it('should accept null and undefined values', () => {
        const transactionEntity: ITransactionEntity = sampleWithRequiredData;
        expectedResult = service.addTransactionEntityToCollectionIfMissing([], null, transactionEntity, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(transactionEntity);
      });

      it('should return initial array if no TransactionEntity is added', () => {
        const transactionEntityCollection: ITransactionEntity[] = [sampleWithRequiredData];
        expectedResult = service.addTransactionEntityToCollectionIfMissing(transactionEntityCollection, undefined, null);
        expect(expectedResult).toEqual(transactionEntityCollection);
      });
    });

    describe('compareTransactionEntity', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTransactionEntity(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 7298 };
        const entity2 = null;

        const compareResult1 = service.compareTransactionEntity(entity1, entity2);
        const compareResult2 = service.compareTransactionEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 7298 };
        const entity2 = { id: 20114 };

        const compareResult1 = service.compareTransactionEntity(entity1, entity2);
        const compareResult2 = service.compareTransactionEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 7298 };
        const entity2 = { id: 7298 };

        const compareResult1 = service.compareTransactionEntity(entity1, entity2);
        const compareResult2 = service.compareTransactionEntity(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
