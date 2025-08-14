import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { IAccountEntity } from '../account-entity.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../account-entity.test-samples';

import { AccountEntityService } from './account-entity.service';

const requireRestSample: IAccountEntity = {
  ...sampleWithRequiredData,
};

describe('AccountEntity Service', () => {
  let service: AccountEntityService;
  let httpMock: HttpTestingController;
  let expectedResult: IAccountEntity | IAccountEntity[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(AccountEntityService);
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

    it('should create a AccountEntity', () => {
      const accountEntity = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(accountEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AccountEntity', () => {
      const accountEntity = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(accountEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AccountEntity', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AccountEntity', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AccountEntity', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAccountEntityToCollectionIfMissing', () => {
      it('should add a AccountEntity to an empty array', () => {
        const accountEntity: IAccountEntity = sampleWithRequiredData;
        expectedResult = service.addAccountEntityToCollectionIfMissing([], accountEntity);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(accountEntity);
      });

      it('should not add a AccountEntity to an array that contains it', () => {
        const accountEntity: IAccountEntity = sampleWithRequiredData;
        const accountEntityCollection: IAccountEntity[] = [
          {
            ...accountEntity,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAccountEntityToCollectionIfMissing(accountEntityCollection, accountEntity);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AccountEntity to an array that doesn't contain it", () => {
        const accountEntity: IAccountEntity = sampleWithRequiredData;
        const accountEntityCollection: IAccountEntity[] = [sampleWithPartialData];
        expectedResult = service.addAccountEntityToCollectionIfMissing(accountEntityCollection, accountEntity);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(accountEntity);
      });

      it('should add only unique AccountEntity to an array', () => {
        const accountEntityArray: IAccountEntity[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const accountEntityCollection: IAccountEntity[] = [sampleWithRequiredData];
        expectedResult = service.addAccountEntityToCollectionIfMissing(accountEntityCollection, ...accountEntityArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const accountEntity: IAccountEntity = sampleWithRequiredData;
        const accountEntity2: IAccountEntity = sampleWithPartialData;
        expectedResult = service.addAccountEntityToCollectionIfMissing([], accountEntity, accountEntity2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(accountEntity);
        expect(expectedResult).toContain(accountEntity2);
      });

      it('should accept null and undefined values', () => {
        const accountEntity: IAccountEntity = sampleWithRequiredData;
        expectedResult = service.addAccountEntityToCollectionIfMissing([], null, accountEntity, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(accountEntity);
      });

      it('should return initial array if no AccountEntity is added', () => {
        const accountEntityCollection: IAccountEntity[] = [sampleWithRequiredData];
        expectedResult = service.addAccountEntityToCollectionIfMissing(accountEntityCollection, undefined, null);
        expect(expectedResult).toEqual(accountEntityCollection);
      });
    });

    describe('compareAccountEntity', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAccountEntity(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 4508 };
        const entity2 = null;

        const compareResult1 = service.compareAccountEntity(entity1, entity2);
        const compareResult2 = service.compareAccountEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 4508 };
        const entity2 = { id: 2852 };

        const compareResult1 = service.compareAccountEntity(entity1, entity2);
        const compareResult2 = service.compareAccountEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 4508 };
        const entity2 = { id: 4508 };

        const compareResult1 = service.compareAccountEntity(entity1, entity2);
        const compareResult2 = service.compareAccountEntity(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
